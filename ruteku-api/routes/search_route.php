<?php

header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

require_once "../config/database.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    http_response_code(405);
    echo json_encode([
        "success" => false,
        "message" => "Method tidak diizinkan"
    ]);
    exit;
}

$origin = trim($_POST["origin"] ?? "");
$destination = trim($_POST["destination"] ?? "");

if (empty($origin) || empty($destination)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Lokasi awal dan tujuan wajib diisi"
    ]);
    exit;
}

function findStop($conn, $keyword) {
    $query = "SELECT * FROM stops 
              WHERE name LIKE :keyword 
              AND is_active = 1 
              LIMIT 1";

    $stmt = $conn->prepare($query);
    $searchKeyword = "%" . $keyword . "%";
    $stmt->bindParam(":keyword", $searchKeyword);
    $stmt->execute();

    return $stmt->fetch(PDO::FETCH_ASSOC);
}

function getLineForStop($conn, $stopId) {
    $query = "SELECT 
                ls.line_id,
                ls.stop_id,
                ls.stop_order,
                tl.name AS line_name,
                tl.transport_type,
                tl.direction,
                tl.color
              FROM line_stops ls
              JOIN transit_lines tl ON ls.line_id = tl.id
              WHERE ls.stop_id = :stop_id
              AND tl.is_active = 1";

    $stmt = $conn->prepare($query);
    $stmt->bindParam(":stop_id", $stopId);
    $stmt->execute();

    return $stmt->fetchAll(PDO::FETCH_ASSOC);
}

function getStopsBetween($conn, $lineId, $fromOrder, $toOrder) {
    if ($fromOrder <= $toOrder) {
        $query = "SELECT 
                    s.id,
                    s.name,
                    s.type,
                    s.latitude,
                    s.longitude,
                    ls.stop_order,
                    ls.time_to_next_minute,
                    ls.distance_to_next_meter
                  FROM line_stops ls
                  JOIN stops s ON ls.stop_id = s.id
                  WHERE ls.line_id = :line_id
                  AND ls.stop_order BETWEEN :from_order AND :to_order
                  ORDER BY ls.stop_order ASC";
    } else {
        $query = "SELECT 
                    s.id,
                    s.name,
                    s.type,
                    s.latitude,
                    s.longitude,
                    ls.stop_order,
                    ls.time_to_next_minute,
                    ls.distance_to_next_meter
                  FROM line_stops ls
                  JOIN stops s ON ls.stop_id = s.id
                  WHERE ls.line_id = :line_id
                  AND ls.stop_order BETWEEN :to_order AND :from_order
                  ORDER BY ls.stop_order DESC";
    }

    $stmt = $conn->prepare($query);
    $stmt->bindParam(":line_id", $lineId);
    $stmt->bindParam(":from_order", $fromOrder);
    $stmt->bindParam(":to_order", $toOrder);
    $stmt->execute();

    return $stmt->fetchAll(PDO::FETCH_ASSOC);
}

function getRoutePoints($conn, $lineId) {
    $query = "SELECT latitude, longitude 
              FROM route_points 
              WHERE line_id = :line_id 
              ORDER BY point_order ASC";

    $stmt = $conn->prepare($query);
    $stmt->bindParam(":line_id", $lineId);
    $stmt->execute();

    return $stmt->fetchAll(PDO::FETCH_ASSOC);
}

function formatStops($stops) {
    $result = [];

    foreach ($stops as $stop) {
        $result[] = [
            "id" => (int) $stop["id"],
            "name" => $stop["name"],
            "type" => $stop["type"],
            "lat" => (double) $stop["latitude"],
            "lng" => (double) $stop["longitude"],
            "stop_order" => (int) $stop["stop_order"]
        ];
    }

    return $result;
}

function formatPolyline($points) {
    $result = [];

    foreach ($points as $point) {
        $result[] = [
            "lat" => (double) $point["latitude"],
            "lng" => (double) $point["longitude"]
        ];
    }

    return $result;
}

function calculateEstimatedTime($stops, $extraWalkingTime = 0) {
    $total = 0;

    for ($i = 0; $i < count($stops) - 1; $i++) {
        $total += (int) $stops[$i]["time_to_next_minute"];
    }

    return $total + $extraWalkingTime;
}

try {
    $originStop = findStop($conn, $origin);
    $destinationStop = findStop($conn, $destination);

    if (!$originStop || !$destinationStop) {
        http_response_code(404);
        echo json_encode([
            "success" => false,
            "message" => "Lokasi awal atau tujuan tidak ditemukan"
        ]);
        exit;
    }

    $originLines = getLineForStop($conn, $originStop["id"]);
    $destinationLines = getLineForStop($conn, $destinationStop["id"]);

    /*
     * CASE 1:
     * Rute langsung dalam satu jalur.
     */
    foreach ($originLines as $originLine) {
        foreach ($destinationLines as $destinationLine) {
            if ($originLine["line_id"] == $destinationLine["line_id"]) {
                $stops = getStopsBetween(
                    $conn,
                    $originLine["line_id"],
                    $originLine["stop_order"],
                    $destinationLine["stop_order"]
                );

                $routePoints = getRoutePoints($conn, $originLine["line_id"]);

                $estimatedTime = calculateEstimatedTime($stops);
                $stopCount = max(count($stops) - 1, 0);

                $steps = [
                    "Naik " . $originLine["line_name"] . " dari " . $originStop["name"] . " arah " . $originLine["direction"] . ".",
                    "Lewati " . $stopCount . " pemberhentian.",
                    "Turun di " . $destinationStop["name"] . "."
                ];

                echo json_encode([
                    "success" => true,
                    "message" => "Rute langsung ditemukan",
                    "route" => [
                        "origin" => $originStop["name"],
                        "destination" => $destinationStop["name"],
                        "estimated_time_minute" => $estimatedTime,
                        "transit_count" => 0,
                        "segments" => [
                            [
                                "segment_type" => "vehicle",
                                "transport_type" => $originLine["transport_type"],
                                "line_id" => (int) $originLine["line_id"],
                                "line_name" => $originLine["line_name"],
                                "direction" => $originLine["direction"],
                                "color" => $originLine["color"],
                                "from" => $originStop["name"],
                                "to" => $destinationStop["name"],
                                "stops" => formatStops($stops),
                                "polyline" => formatPolyline($routePoints),
                                "instruction" => "Naik " . $originLine["line_name"] . " dari " . $originStop["name"] . " arah " . $originLine["direction"] . ", lalu turun di " . $destinationStop["name"] . "."
                            ]
                        ],
                        "steps" => $steps
                    ]
                ]);
                exit;
            }
        }
    }

    /*
     * CASE 2:
     * Rute beda moda dengan walking transfer.
     *
     * Contoh:
     * Origin: Stasiun Bogor
     * Destination: Halte Monas
     *
     * Segment 1: Bogor -> Sudirman
     * Transfer: Sudirman -> Tosari
     * Segment 2: Tosari -> Monas
     */
    foreach ($originLines as $originLine) {
        $queryTransfer = "SELECT 
                            tr.*,
                            fs.name AS from_stop_name,
                            fs.latitude AS from_lat,
                            fs.longitude AS from_lng,
                            ts.name AS to_stop_name,
                            ts.latitude AS to_lat,
                            ts.longitude AS to_lng
                          FROM transfers tr
                          JOIN stops fs ON tr.from_stop_id = fs.id
                          JOIN stops ts ON tr.to_stop_id = ts.id";

        $transferStmt = $conn->prepare($queryTransfer);
        $transferStmt->execute();
        $transfers = $transferStmt->fetchAll(PDO::FETCH_ASSOC);

        foreach ($transfers as $transfer) {
            $transferFromLines = getLineForStop($conn, $transfer["from_stop_id"]);
            $transferToLines = getLineForStop($conn, $transfer["to_stop_id"]);

            foreach ($transferFromLines as $fromLine) {
                if ($fromLine["line_id"] != $originLine["line_id"]) {
                    continue;
                }

                foreach ($destinationLines as $destinationLine) {
                    foreach ($transferToLines as $toLine) {
                        if ($toLine["line_id"] != $destinationLine["line_id"]) {
                            continue;
                        }

                        $segment1Stops = getStopsBetween(
                            $conn,
                            $originLine["line_id"],
                            $originLine["stop_order"],
                            $fromLine["stop_order"]
                        );

                        $segment2Stops = getStopsBetween(
                            $conn,
                            $destinationLine["line_id"],
                            $toLine["stop_order"],
                            $destinationLine["stop_order"]
                        );

                        $segment1Points = getRoutePoints($conn, $originLine["line_id"]);
                        $segment2Points = getRoutePoints($conn, $destinationLine["line_id"]);

                        $walkingPolyline = [
                            [
                                "lat" => (double) $transfer["from_lat"],
                                "lng" => (double) $transfer["from_lng"]
                            ],
                            [
                                "lat" => (double) $transfer["to_lat"],
                                "lng" => (double) $transfer["to_lng"]
                            ]
                        ];

                        $estimatedTime =
                            calculateEstimatedTime($segment1Stops) +
                            (int) $transfer["walking_time_minute"] +
                            calculateEstimatedTime($segment2Stops);

                        $steps = [
                            "Naik " . $originLine["line_name"] . " dari " . $originStop["name"] . " arah " . $originLine["direction"] . ".",
                            "Turun di " . $transfer["from_stop_name"] . ".",
                            "Jalan kaki " . $transfer["distance_meter"] . " meter menuju " . $transfer["to_stop_name"] . ", sekitar " . $transfer["walking_time_minute"] . " menit.",
                            "Naik " . $destinationLine["line_name"] . " arah " . $destinationLine["direction"] . ".",
                            "Turun di " . $destinationStop["name"] . "."
                        ];

                        echo json_encode([
                            "success" => true,
                            "message" => "Rute dengan transfer ditemukan",
                            "route" => [
                                "origin" => $originStop["name"],
                                "destination" => $destinationStop["name"],
                                "estimated_time_minute" => $estimatedTime,
                                "transit_count" => 1,
                                "segments" => [
                                    [
                                        "segment_type" => "vehicle",
                                        "transport_type" => $originLine["transport_type"],
                                        "line_id" => (int) $originLine["line_id"],
                                        "line_name" => $originLine["line_name"],
                                        "direction" => $originLine["direction"],
                                        "color" => $originLine["color"],
                                        "from" => $originStop["name"],
                                        "to" => $transfer["from_stop_name"],
                                        "stops" => formatStops($segment1Stops),
                                        "polyline" => formatPolyline($segment1Points),
                                        "instruction" => "Naik " . $originLine["line_name"] . " dari " . $originStop["name"] . " arah " . $originLine["direction"] . ", lalu turun di " . $transfer["from_stop_name"] . "."
                                    ],
                                    [
                                        "segment_type" => "walk",
                                        "transport_type" => "Jalan Kaki",
                                        "from" => $transfer["from_stop_name"],
                                        "to" => $transfer["to_stop_name"],
                                        "distance_meter" => (int) $transfer["distance_meter"],
                                        "walking_time_minute" => (int) $transfer["walking_time_minute"],
                                        "polyline" => $walkingPolyline,
                                        "instruction" => $transfer["instruction"]
                                    ],
                                    [
                                        "segment_type" => "vehicle",
                                        "transport_type" => $destinationLine["transport_type"],
                                        "line_id" => (int) $destinationLine["line_id"],
                                        "line_name" => $destinationLine["line_name"],
                                        "direction" => $destinationLine["direction"],
                                        "color" => $destinationLine["color"],
                                        "from" => $transfer["to_stop_name"],
                                        "to" => $destinationStop["name"],
                                        "stops" => formatStops($segment2Stops),
                                        "polyline" => formatPolyline($segment2Points),
                                        "instruction" => "Naik " . $destinationLine["line_name"] . " dari " . $transfer["to_stop_name"] . " arah " . $destinationLine["direction"] . ", lalu turun di " . $destinationStop["name"] . "."
                                    ]
                                ],
                                "steps" => $steps
                            ]
                        ]);
                        exit;
                    }
                }
            }
        }
    }

    http_response_code(404);
    echo json_encode([
        "success" => false,
        "message" => "Rute belum tersedia di database"
    ]);

} catch (PDOException $e) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Gagal mencari rute",
        "error" => $e->getMessage()
    ]);
}
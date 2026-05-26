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

$user_id = $_POST["user_id"] ?? "";
$origin = $_POST["origin"] ?? "";
$destination = $_POST["destination"] ?? "";
$estimated_time_minute = $_POST["estimated_time_minute"] ?? 0;
$transit_count = $_POST["transit_count"] ?? 0;
$transport_summary = $_POST["transport_summary"] ?? "";
$route_json = $_POST["route_json"] ?? "";

$user_id = trim($user_id);
$origin = trim($origin);
$destination = trim($destination);
$transport_summary = trim($transport_summary);
$route_json = trim($route_json);

if (empty($user_id) || empty($origin) || empty($destination) || empty($route_json)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Data favorit belum lengkap"
    ]);
    exit;
}

try {
    $checkQuery = "SELECT id FROM favorites 
                   WHERE user_id = :user_id 
                   AND origin = :origin 
                   AND destination = :destination 
                   LIMIT 1";

    $checkStmt = $conn->prepare($checkQuery);
    $checkStmt->bindParam(":user_id", $user_id);
    $checkStmt->bindParam(":origin", $origin);
    $checkStmt->bindParam(":destination", $destination);
    $checkStmt->execute();

    if ($checkStmt->rowCount() > 0) {
        http_response_code(409);
        echo json_encode([
            "success" => false,
            "message" => "Rute ini sudah ada di favorit"
        ]);
        exit;
    }

    $query = "INSERT INTO favorites 
        (user_id, origin, destination, estimated_time_minute, transit_count, transport_summary, route_json)
        VALUES
        (:user_id, :origin, :destination, :estimated_time_minute, :transit_count, :transport_summary, :route_json)";

    $stmt = $conn->prepare($query);
    $stmt->bindParam(":user_id", $user_id);
    $stmt->bindParam(":origin", $origin);
    $stmt->bindParam(":destination", $destination);
    $stmt->bindParam(":estimated_time_minute", $estimated_time_minute);
    $stmt->bindParam(":transit_count", $transit_count);
    $stmt->bindParam(":transport_summary", $transport_summary);
    $stmt->bindParam(":route_json", $route_json);

    $stmt->execute();

    echo json_encode([
        "success" => true,
        "message" => "Rute berhasil ditambahkan ke favorit"
    ]);

} catch (PDOException $e) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Gagal menambahkan favorit",
        "error" => $e->getMessage()
    ]);
}
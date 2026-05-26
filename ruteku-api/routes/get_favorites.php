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
$user_id = trim($user_id);

if (empty($user_id)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "User ID wajib diisi"
    ]);
    exit;
}

try {
    $query = "SELECT 
                id,
                user_id,
                origin,
                destination,
                estimated_time_minute,
                transit_count,
                transport_summary,
                route_json,
                created_at
              FROM favorites
              WHERE user_id = :user_id
              ORDER BY created_at DESC";

    $stmt = $conn->prepare($query);
    $stmt->bindParam(":user_id", $user_id);
    $stmt->execute();

    $favorites = $stmt->fetchAll(PDO::FETCH_ASSOC);

    echo json_encode([
        "success" => true,
        "message" => "Data favorit berhasil diambil",
        "favorites" => $favorites
    ]);

} catch (PDOException $e) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Gagal mengambil data favorit",
        "error" => $e->getMessage()
    ]);
}
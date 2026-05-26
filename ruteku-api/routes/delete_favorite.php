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

$id = $_POST["id"] ?? "";
$user_id = $_POST["user_id"] ?? "";

$id = trim($id);
$user_id = trim($user_id);

if (empty($id) || empty($user_id)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "ID favorit dan User ID wajib diisi"
    ]);
    exit;
}

try {
    $query = "DELETE FROM favorites 
              WHERE id = :id 
              AND user_id = :user_id";

    $stmt = $conn->prepare($query);
    $stmt->bindParam(":id", $id);
    $stmt->bindParam(":user_id", $user_id);
    $stmt->execute();

    if ($stmt->rowCount() > 0) {
        echo json_encode([
            "success" => true,
            "message" => "Rute favorit berhasil dihapus"
        ]);
    } else {
        http_response_code(404);
        echo json_encode([
            "success" => false,
            "message" => "Rute favorit tidak ditemukan"
        ]);
    }

} catch (PDOException $e) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Gagal menghapus favorit",
        "error" => $e->getMessage()
    ]);
}
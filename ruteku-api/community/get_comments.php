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

$post_id = trim($_POST["post_id"] ?? "");
$user_id = trim($_POST["user_id"] ?? "0");

if (empty($post_id)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Post ID wajib diisi"
    ]);
    exit;
}

try {
    $query = "SELECT 
                pc.id,
                pc.post_id,
                pc.user_id,
                u.full_name,
                u.username,
                pc.comment,
                pc.created_at
              FROM post_comments pc
              JOIN users u ON pc.user_id = u.id
              WHERE pc.post_id = :post_id
              ORDER BY 
                CASE WHEN pc.user_id = :user_id THEN 0 ELSE 1 END,
                pc.created_at DESC";

    $stmt = $conn->prepare($query);
    $stmt->bindParam(":post_id", $post_id);
    $stmt->bindParam(":user_id", $user_id);
    $stmt->execute();

    $comments = $stmt->fetchAll(PDO::FETCH_ASSOC);

    echo json_encode([
        "success" => true,
        "message" => "Komentar berhasil diambil",
        "comments" => $comments
    ]);

} catch (PDOException $e) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Gagal mengambil komentar",
        "error" => $e->getMessage()
    ]);
}
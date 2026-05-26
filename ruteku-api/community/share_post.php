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
$user_id = trim($_POST["user_id"] ?? "");

if (empty($post_id) || empty($user_id)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Post ID dan User ID wajib diisi"
    ]);
    exit;
}

try {
    $insertQuery = "INSERT INTO post_shares (post_id, user_id) 
                    VALUES (:post_id, :user_id)";

    $insertStmt = $conn->prepare($insertQuery);
    $insertStmt->bindParam(":post_id", $post_id);
    $insertStmt->bindParam(":user_id", $user_id);
    $insertStmt->execute();

    $updateQuery = "UPDATE community_posts 
                    SET share_count = share_count + 1 
                    WHERE id = :post_id";

    $updateStmt = $conn->prepare($updateQuery);
    $updateStmt->bindParam(":post_id", $post_id);
    $updateStmt->execute();

    echo json_encode([
        "success" => true,
        "message" => "Postingan berhasil dibagikan"
    ]);

} catch (PDOException $e) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Gagal membagikan postingan",
        "error" => $e->getMessage()
    ]);
}
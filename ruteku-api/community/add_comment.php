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
$comment = trim($_POST["comment"] ?? "");

if (empty($post_id) || empty($user_id) || empty($comment)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Post ID, User ID, dan komentar wajib diisi"
    ]);
    exit;
}

try {
    $insertQuery = "INSERT INTO post_comments (post_id, user_id, comment) 
                    VALUES (:post_id, :user_id, :comment)";

    $insertStmt = $conn->prepare($insertQuery);
    $insertStmt->bindParam(":post_id", $post_id);
    $insertStmt->bindParam(":user_id", $user_id);
    $insertStmt->bindParam(":comment", $comment);
    $insertStmt->execute();

    $updateQuery = "UPDATE community_posts 
                    SET comment_count = comment_count + 1 
                    WHERE id = :post_id";

    $updateStmt = $conn->prepare($updateQuery);
    $updateStmt->bindParam(":post_id", $post_id);
    $updateStmt->execute();

    echo json_encode([
        "success" => true,
        "message" => "Komentar berhasil ditambahkan"
    ]);

} catch (PDOException $e) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Gagal menambahkan komentar",
        "error" => $e->getMessage()
    ]);
}
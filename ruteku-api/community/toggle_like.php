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
    $checkQuery = "SELECT id FROM post_likes 
                   WHERE post_id = :post_id AND user_id = :user_id 
                   LIMIT 1";

    $checkStmt = $conn->prepare($checkQuery);
    $checkStmt->bindParam(":post_id", $post_id);
    $checkStmt->bindParam(":user_id", $user_id);
    $checkStmt->execute();

    if ($checkStmt->rowCount() > 0) {
        $deleteQuery = "DELETE FROM post_likes 
                        WHERE post_id = :post_id AND user_id = :user_id";

        $deleteStmt = $conn->prepare($deleteQuery);
        $deleteStmt->bindParam(":post_id", $post_id);
        $deleteStmt->bindParam(":user_id", $user_id);
        $deleteStmt->execute();

        $updateQuery = "UPDATE community_posts 
                        SET like_count = GREATEST(like_count - 1, 0) 
                        WHERE id = :post_id";

        $updateStmt = $conn->prepare($updateQuery);
        $updateStmt->bindParam(":post_id", $post_id);
        $updateStmt->execute();

        echo json_encode([
            "success" => true,
            "message" => "Like dibatalkan",
            "is_liked" => 0
        ]);
        exit;
    }

    $insertQuery = "INSERT INTO post_likes (post_id, user_id) 
                    VALUES (:post_id, :user_id)";

    $insertStmt = $conn->prepare($insertQuery);
    $insertStmt->bindParam(":post_id", $post_id);
    $insertStmt->bindParam(":user_id", $user_id);
    $insertStmt->execute();

    $updateQuery = "UPDATE community_posts 
                    SET like_count = like_count + 1 
                    WHERE id = :post_id";

    $updateStmt = $conn->prepare($updateQuery);
    $updateStmt->bindParam(":post_id", $post_id);
    $updateStmt->execute();

    echo json_encode([
        "success" => true,
        "message" => "Postingan disukai",
        "is_liked" => 1
    ]);

} catch (PDOException $e) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Gagal memproses like",
        "error" => $e->getMessage()
    ]);
}
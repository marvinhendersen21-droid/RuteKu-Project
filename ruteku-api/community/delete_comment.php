<?php

header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST, GET");
header("Access-Control-Allow-Headers: Content-Type");

require_once "../config/database.php";

$comment_id = $_POST["comment_id"] ?? $_GET["comment_id"] ?? "";
$user_id = $_POST["user_id"] ?? $_GET["user_id"] ?? "";

$comment_id = intval($comment_id);
$user_id = intval($user_id);

if ($comment_id <= 0 || $user_id <= 0) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Data tidak lengkap",
        "debug" => [
            "comment_id" => $comment_id,
            "user_id" => $user_id
        ]
    ]);
    exit;
}

try {
    // Cek komentar dan pastikan komentar milik user yang sedang login
    $checkQuery = "SELECT id, post_id, user_id 
                   FROM post_comments 
                   WHERE id = :comment_id 
                   LIMIT 1";

    $checkStmt = $conn->prepare($checkQuery);
    $checkStmt->bindParam(":comment_id", $comment_id, PDO::PARAM_INT);
    $checkStmt->execute();

    $comment = $checkStmt->fetch(PDO::FETCH_ASSOC);

    if (!$comment) {
        echo json_encode([
            "success" => false,
            "message" => "Komentar tidak ditemukan"
        ]);
        exit;
    }

    if (intval($comment["user_id"]) !== $user_id) {
        echo json_encode([
            "success" => false,
            "message" => "Komentar bukan milik Anda",
            "debug" => [
                "comment_user_id" => intval($comment["user_id"]),
                "current_user_id" => $user_id
            ]
        ]);
        exit;
    }

    $post_id = intval($comment["post_id"]);

    // Hapus komentar
    $deleteQuery = "DELETE FROM post_comments 
                    WHERE id = :comment_id 
                    AND user_id = :user_id";

    $deleteStmt = $conn->prepare($deleteQuery);
    $deleteStmt->bindParam(":comment_id", $comment_id, PDO::PARAM_INT);
    $deleteStmt->bindParam(":user_id", $user_id, PDO::PARAM_INT);
    $deleteStmt->execute();

    if ($deleteStmt->rowCount() <= 0) {
        echo json_encode([
            "success" => false,
            "message" => "Tidak ada komentar yang terhapus"
        ]);
        exit;
    }

    // Kurangi jumlah komentar di postingan
    $updateQuery = "UPDATE community_posts 
                    SET comment_count = CASE 
                        WHEN comment_count > 0 THEN comment_count - 1 
                        ELSE 0 
                    END
                    WHERE id = :post_id";

    $updateStmt = $conn->prepare($updateQuery);
    $updateStmt->bindParam(":post_id", $post_id, PDO::PARAM_INT);
    $updateStmt->execute();

    echo json_encode([
        "success" => true,
        "message" => "Komentar berhasil dihapus"
    ]);

} catch (PDOException $e) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Gagal menghapus komentar",
        "error" => $e->getMessage()
    ]);
}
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

$user_id = trim($_POST["user_id"] ?? "");

if (empty($user_id)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "User ID wajib diisi"
    ]);
    exit;
}

$baseUrl = "http://" . $_SERVER["HTTP_HOST"] . "/ruteku-api/";

try {
    $query = "SELECT 
                cp.id,
                cp.user_id,
                u.full_name,
                u.username,
                u.email,
                cp.category,
                cp.location,
                cp.content,
                cp.image_url,
                cp.like_count,
                cp.comment_count,
                cp.share_count,
                cp.created_at,
                CASE 
                    WHEN pl.id IS NULL THEN 0 
                    ELSE 1 
                END AS is_liked
              FROM community_posts cp
              JOIN users u ON cp.user_id = u.id
              LEFT JOIN post_likes pl 
                ON cp.id = pl.post_id 
                AND pl.user_id = :user_id
              ORDER BY cp.created_at DESC";

    $stmt = $conn->prepare($query);
    $stmt->bindParam(":user_id", $user_id);
    $stmt->execute();

    $posts = $stmt->fetchAll(PDO::FETCH_ASSOC);

    foreach ($posts as &$post) {
        $imageQuery = "SELECT image_url 
                       FROM community_post_images 
                       WHERE post_id = :post_id
                       ORDER BY id ASC";

        $imageStmt = $conn->prepare($imageQuery);
        $imageStmt->bindParam(":post_id", $post["id"]);
        $imageStmt->execute();

        $images = $imageStmt->fetchAll(PDO::FETCH_ASSOC);

        $imageUrls = [];

        foreach ($images as $image) {
            $imageUrls[] = $baseUrl . $image["image_url"];
        }

        $post["images"] = $imageUrls;
        $post["is_liked"] = (int) $post["is_liked"];
        $post["like_count"] = (int) $post["like_count"];
        $post["comment_count"] = (int) $post["comment_count"];
        $post["share_count"] = (int) $post["share_count"];
    }

    echo json_encode([
        "success" => true,
        "message" => "Data postingan berhasil diambil",
        "posts" => $posts
    ]);

} catch (PDOException $e) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Gagal mengambil postingan",
        "error" => $e->getMessage()
    ]);
}
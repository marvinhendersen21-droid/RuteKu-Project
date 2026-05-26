<?php

header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, POST");
header("Access-Control-Allow-Headers: Content-Type");

require_once "../config/database.php";

try {
    $query = "SELECT 
                u.id,
                u.full_name,
                u.username,
                u.email,
                COUNT(DISTINCT cp.id) AS total_posts,
                COALESCE(SUM(cp.like_count), 0) AS total_likes_received,
                COUNT(DISTINCT pc.id) AS total_comments,
                (
                    COUNT(DISTINCT cp.id) * 3 +
                    COALESCE(SUM(cp.like_count), 0) * 2 +
                    COUNT(DISTINCT pc.id)
                ) AS contribution_score
              FROM users u
              LEFT JOIN community_posts cp ON u.id = cp.user_id
              LEFT JOIN post_comments pc ON u.id = pc.user_id
              GROUP BY u.id, u.full_name, u.username, u.email
              HAVING contribution_score > 0
              ORDER BY contribution_score DESC
              LIMIT 20";

    $stmt = $conn->prepare($query);
    $stmt->execute();

    $contributors = $stmt->fetchAll(PDO::FETCH_ASSOC);

    echo json_encode([
        "success" => true,
        "message" => "Data kontributor aktif berhasil diambil",
        "contributors" => $contributors
    ]);

} catch (PDOException $e) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Gagal mengambil kontributor aktif",
        "error" => $e->getMessage()
    ]);
}
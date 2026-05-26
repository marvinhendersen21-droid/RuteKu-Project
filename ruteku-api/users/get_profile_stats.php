<?php

header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

require_once "../config/database.php";

$user_id = $_POST["user_id"] ?? "";
$user_id = intval($user_id);

if ($user_id <= 0) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "User ID tidak valid",
        "stats" => null
    ]);
    exit;
}

try {
    $query = "SELECT 
                COUNT(cp.id) AS active_reports,
                COALESCE(SUM(cp.like_count), 0) AS total_likes,
                COALESCE(SUM(cp.comment_count), 0) AS total_comments,
                COALESCE(SUM(cp.share_count), 0) AS total_shares
              FROM community_posts cp
              WHERE cp.user_id = :user_id";

    $stmt = $conn->prepare($query);
    $stmt->bindParam(":user_id", $user_id, PDO::PARAM_INT);
    $stmt->execute();

    $data = $stmt->fetch(PDO::FETCH_ASSOC);

    $active_reports = intval($data["active_reports"] ?? 0);
    $total_likes = intval($data["total_likes"] ?? 0);
    $total_comments = intval($data["total_comments"] ?? 0);
    $total_shares = intval($data["total_shares"] ?? 0);

    $contributor_score = ($active_reports * 10) + ($total_likes * 2) + ($total_comments * 1) + ($total_shares * 1);

    echo json_encode([
        "success" => true,
        "message" => "Statistik profil berhasil diambil",
        "stats" => [
            "active_reports" => $active_reports,
            "total_likes" => $total_likes,
            "contributor_score" => $contributor_score
        ]
    ]);

} catch (PDOException $e) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Gagal mengambil statistik profil",
        "error" => $e->getMessage(),
        "stats" => null
    ]);
}
?>
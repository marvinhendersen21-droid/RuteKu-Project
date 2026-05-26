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
$category = trim($_POST["category"] ?? "");
$location = trim($_POST["location"] ?? "");
$content = trim($_POST["content"] ?? "");

if (empty($user_id) || empty($category) || empty($location) || empty($content)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "User, kategori, lokasi, dan isi laporan wajib diisi"
    ]);
    exit;
}

$uploadDir = "../uploads/community/";
$publicPath = "uploads/community/";

if (!is_dir($uploadDir)) {
    mkdir($uploadDir, 0777, true);
}

try {
    $conn->beginTransaction();

    $query = "INSERT INTO community_posts
                (user_id, category, location, content, image_url, like_count, comment_count, share_count)
              VALUES
                (:user_id, :category, :location, :content, NULL, 0, 0, 0)";

    $stmt = $conn->prepare($query);
    $stmt->bindParam(":user_id", $user_id);
    $stmt->bindParam(":category", $category);
    $stmt->bindParam(":location", $location);
    $stmt->bindParam(":content", $content);
    $stmt->execute();

    $postId = $conn->lastInsertId();

    if (isset($_FILES["images"])) {
        $totalImages = count($_FILES["images"]["name"]);

        if ($totalImages > 5) {
            $conn->rollBack();

            http_response_code(400);
            echo json_encode([
                "success" => false,
                "message" => "Maksimal upload 5 gambar"
            ]);
            exit;
        }

        for ($i = 0; $i < $totalImages; $i++) {
            if ($_FILES["images"]["error"][$i] !== UPLOAD_ERR_OK) {
                continue;
            }

            $tmpName = $_FILES["images"]["tmp_name"][$i];
            $originalName = $_FILES["images"]["name"][$i];
            $fileSize = $_FILES["images"]["size"][$i];

            $extension = strtolower(pathinfo($originalName, PATHINFO_EXTENSION));
            $allowedExtensions = ["jpg", "jpeg", "png", "webp"];

            if (!in_array($extension, $allowedExtensions)) {
                $conn->rollBack();

                http_response_code(400);
                echo json_encode([
                    "success" => false,
                    "message" => "Format gambar harus JPG, JPEG, PNG, atau WEBP"
                ]);
                exit;
            }

            if ($fileSize > 5 * 1024 * 1024) {
                $conn->rollBack();

                http_response_code(400);
                echo json_encode([
                    "success" => false,
                    "message" => "Ukuran setiap gambar maksimal 5MB"
                ]);
                exit;
            }

            $newFileName = "post_" . $postId . "_" . time() . "_" . $i . "." . $extension;
            $targetPath = $uploadDir . $newFileName;
            $imageUrl = $publicPath . $newFileName;

            if (move_uploaded_file($tmpName, $targetPath)) {
                $imageQuery = "INSERT INTO community_post_images (post_id, image_url)
                               VALUES (:post_id, :image_url)";

                $imageStmt = $conn->prepare($imageQuery);
                $imageStmt->bindParam(":post_id", $postId);
                $imageStmt->bindParam(":image_url", $imageUrl);
                $imageStmt->execute();

                if ($i === 0) {
                    $updateCoverQuery = "UPDATE community_posts 
                                         SET image_url = :image_url 
                                         WHERE id = :post_id";

                    $updateCoverStmt = $conn->prepare($updateCoverQuery);
                    $updateCoverStmt->bindParam(":image_url", $imageUrl);
                    $updateCoverStmt->bindParam(":post_id", $postId);
                    $updateCoverStmt->execute();
                }
            }
        }
    }

    $conn->commit();

    echo json_encode([
        "success" => true,
        "message" => "Laporan berhasil dibuat"
    ]);

} catch (PDOException $e) {
    if ($conn->inTransaction()) {
        $conn->rollBack();
    }

    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Gagal membuat laporan",
        "error" => $e->getMessage()
    ]);
}
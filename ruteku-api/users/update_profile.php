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
$full_name = $_POST["full_name"] ?? "";
$username = $_POST["username"] ?? "";
$email = $_POST["email"] ?? "";
$phone = $_POST["phone"] ?? "";
$location = $_POST["location"] ?? "";

$id = trim($id);
$full_name = trim($full_name);
$username = trim($username);
$email = trim($email);
$phone = trim($phone);
$location = trim($location);

if (
    empty($id) ||
    empty($full_name) ||
    empty($username) ||
    empty($email)
) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "ID, nama, username, dan email wajib diisi"
    ]);
    exit;
}

if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Format email tidak valid"
    ]);
    exit;
}

try {
    $checkQuery = "SELECT id FROM users 
                   WHERE (email = :email OR username = :username) 
                   AND id != :id 
                   LIMIT 1";

    $checkStmt = $conn->prepare($checkQuery);
    $checkStmt->bindParam(":email", $email);
    $checkStmt->bindParam(":username", $username);
    $checkStmt->bindParam(":id", $id);
    $checkStmt->execute();

    if ($checkStmt->rowCount() > 0) {
        http_response_code(409);
        echo json_encode([
            "success" => false,
            "message" => "Email atau username sudah digunakan user lain"
        ]);
        exit;
    }

    $query = "UPDATE users SET 
                full_name = :full_name,
                username = :username,
                email = :email,
                phone = :phone,
                location = :location
              WHERE id = :id";

    $stmt = $conn->prepare($query);
    $stmt->bindParam(":full_name", $full_name);
    $stmt->bindParam(":username", $username);
    $stmt->bindParam(":email", $email);
    $stmt->bindParam(":phone", $phone);
    $stmt->bindParam(":location", $location);
    $stmt->bindParam(":id", $id);

    $stmt->execute();

    $selectQuery = "SELECT id, full_name, username, email, phone, location, profile_photo, created_at 
                    FROM users 
                    WHERE id = :id 
                    LIMIT 1";

    $selectStmt = $conn->prepare($selectQuery);
    $selectStmt->bindParam(":id", $id);
    $selectStmt->execute();

    $user = $selectStmt->fetch(PDO::FETCH_ASSOC);

    echo json_encode([
        "success" => true,
        "message" => "Profil berhasil diperbarui",
        "user" => $user
    ]);

} catch (PDOException $e) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Gagal memperbarui profil",
        "error" => $e->getMessage()
    ]);
}
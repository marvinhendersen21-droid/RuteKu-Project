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

$full_name = $_POST["full_name"] ?? "";
$username = $_POST["username"] ?? "";
$email = $_POST["email"] ?? "";
$phone = $_POST["phone"] ?? "";
$location = $_POST["location"] ?? "";
$password = $_POST["password"] ?? "";

$full_name = trim($full_name);
$username = trim($username);
$email = trim($email);
$phone = trim($phone);
$location = trim($location);
$password = trim($password);

if (
    empty($full_name) ||
    empty($username) ||
    empty($email) ||
    empty($password)
) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Nama, username, email, dan password wajib diisi"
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

if (strlen($password) < 8) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Password minimal 8 karakter"
    ]);
    exit;
}

try {
    $checkQuery = "SELECT id FROM users WHERE email = :email OR username = :username LIMIT 1";
    $checkStmt = $conn->prepare($checkQuery);
    $checkStmt->bindParam(":email", $email);
    $checkStmt->bindParam(":username", $username);
    $checkStmt->execute();

    if ($checkStmt->rowCount() > 0) {
        http_response_code(409);
        echo json_encode([
            "success" => false,
            "message" => "Email atau username sudah digunakan"
        ]);
        exit;
    }

    $hashedPassword = password_hash($password, PASSWORD_DEFAULT);

    $query = "INSERT INTO users 
        (full_name, username, email, phone, location, password, profile_photo)
        VALUES 
        (:full_name, :username, :email, :phone, :location, :password, NULL)";

    $stmt = $conn->prepare($query);
    $stmt->bindParam(":full_name", $full_name);
    $stmt->bindParam(":username", $username);
    $stmt->bindParam(":email", $email);
    $stmt->bindParam(":phone", $phone);
    $stmt->bindParam(":location", $location);
    $stmt->bindParam(":password", $hashedPassword);

    $stmt->execute();

    echo json_encode([
        "success" => true,
        "message" => "Register berhasil",
        "user" => [
            "id" => $conn->lastInsertId(),
            "full_name" => $full_name,
            "username" => $username,
            "email" => $email,
            "phone" => $phone,
            "location" => $location
        ]
    ]);

} catch (PDOException $e) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Register gagal",
        "error" => $e->getMessage()
    ]);
}
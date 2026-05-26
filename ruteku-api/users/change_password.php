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
$current_password = $_POST["current_password"] ?? "";
$new_password = $_POST["new_password"] ?? "";

$id = trim($id);
$current_password = trim($current_password);
$new_password = trim($new_password);

if (empty($id) || empty($current_password) || empty($new_password)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "ID, password saat ini, dan password baru wajib diisi"
    ]);
    exit;
}

if (strlen($new_password) < 8) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Password baru minimal 8 karakter"
    ]);
    exit;
}

try {
    $query = "SELECT id, password FROM users WHERE id = :id LIMIT 1";
    $stmt = $conn->prepare($query);
    $stmt->bindParam(":id", $id);
    $stmt->execute();

    if ($stmt->rowCount() === 0) {
        http_response_code(404);
        echo json_encode([
            "success" => false,
            "message" => "User tidak ditemukan"
        ]);
        exit;
    }

    $user = $stmt->fetch(PDO::FETCH_ASSOC);

    if (!password_verify($current_password, $user["password"])) {
        http_response_code(401);
        echo json_encode([
            "success" => false,
            "message" => "Password saat ini salah"
        ]);
        exit;
    }

    $hashedPassword = password_hash($new_password, PASSWORD_DEFAULT);

    $updateQuery = "UPDATE users SET password = :password WHERE id = :id";
    $updateStmt = $conn->prepare($updateQuery);
    $updateStmt->bindParam(":password", $hashedPassword);
    $updateStmt->bindParam(":id", $id);
    $updateStmt->execute();

    echo json_encode([
        "success" => true,
        "message" => "Password berhasil diperbarui"
    ]);

} catch (PDOException $e) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Gagal memperbarui password",
        "error" => $e->getMessage()
    ]);
}
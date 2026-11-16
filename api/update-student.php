<?php
require_once 'connection.php';

$tableName = getTableName($conn);

$id = isset($_POST['id']) ? (int)$_POST['id'] : 0;
$name = isset($_POST['name']) ? trim($_POST['name']) : '';
$email = isset($_POST['email']) ? trim($_POST['email']) : '';
$phone = isset($_POST['phone']) ? trim($_POST['phone']) : '';

if ($id <= 0 || empty($name) || empty($email) || empty($phone)) {
    $raw = file_get_contents('php://input');
    $jsonData = json_decode($raw, true);
    if ($jsonData) {
        $id = isset($jsonData['id']) ? (int)$jsonData['id'] : $id;
        $name = isset($jsonData['name']) ? trim($jsonData['name']) : $name;
        $email = isset($jsonData['email']) ? trim($jsonData['email']) : $email;
        $phone = isset($jsonData['phone']) ? trim($jsonData['phone']) : $phone;
    }
}

if ($id <= 0 || empty($name) || empty($email) || empty($phone)) {
    http_response_code(400);
    echo json_encode([
        "status" => "error",
        "message" => "Thiếu thông tin cập nhật (ID, Name, Email, Phone)!"
    ]);
    exit();
}

$stmt = $conn->prepare("UPDATE `{$tableName}` SET name = ?, email = ?, phone = ? WHERE id = ?");
$stmt->bind_param("sssi", $name, $email, $phone, $id);

if ($stmt->execute()) {
    echo json_encode([
        "status" => "success",
        "message" => "Cập nhật sinh viên thành công!",
        "data" => [
            "id" => $id,
            "name" => $name,
            "email" => $email,
            "phone" => $phone
        ]
    ]);
} else {
    http_response_code(500);
    echo json_encode([
        "status" => "error",
        "message" => "Lỗi cập nhật sinh viên: " . $stmt->error
    ]);
}

$stmt->close();
$conn->close();
?>

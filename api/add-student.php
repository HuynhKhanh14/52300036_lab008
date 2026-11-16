<?php
require_once 'connection.php';

$tableName = getTableName($conn);

$name = isset($_POST['name']) ? trim($_POST['name']) : '';
$email = isset($_POST['email']) ? trim($_POST['email']) : '';
$phone = isset($_POST['phone']) ? trim($_POST['phone']) : '';

if (empty($name) || empty($email) || empty($phone)) {
    $raw = file_get_contents('php://input');
    $jsonData = json_decode($raw, true);
    if ($jsonData) {
        $name = isset($jsonData['name']) ? trim($jsonData['name']) : $name;
        $email = isset($jsonData['email']) ? trim($jsonData['email']) : $email;
        $phone = isset($jsonData['phone']) ? trim($jsonData['phone']) : $phone;
    }
}

if (empty($name) || empty($email) || empty($phone)) {
    http_response_code(400);
    echo json_encode([
        "status" => "error",
        "message" => "Vui lòng nhập đầy đủ Name, Email và Phone!"
    ]);
    exit();
}

$stmt = $conn->prepare("INSERT INTO `{$tableName}` (name, email, phone) VALUES (?, ?, ?)");
$stmt->bind_param("sss", $name, $email, $phone);

if ($stmt->execute()) {
    $newId = $stmt->insert_id;
    echo json_encode([
        "status" => "success",
        "message" => "Thêm sinh viên thành công!",
        "data" => [
            "id" => $newId,
            "name" => $name,
            "email" => $email,
            "phone" => $phone
        ]
    ]);
} else {
    http_response_code(500);
    echo json_encode([
        "status" => "error",
        "message" => "Lỗi thêm sinh viên: " . $stmt->error
    ]);
}

$stmt->close();
$conn->close();
?>

<?php
require_once 'connection.php';

$tableName = getTableName($conn);

$id = isset($_POST['id']) ? (int)$_POST['id'] : 0;

if ($id <= 0) {
    $raw = file_get_contents('php://input');
    $jsonData = json_decode($raw, true);
    if ($jsonData && isset($jsonData['id'])) {
        $id = (int)$jsonData['id'];
    }
}

if ($id <= 0 && isset($_GET['id'])) {
    $id = (int)$_GET['id'];
}

if ($id <= 0) {
    http_response_code(400);
    echo json_encode([
        "status" => "error",
        "message" => "Thiếu ID sinh viên cần xóa!"
    ]);
    exit();
}

$stmt = $conn->prepare("DELETE FROM `{$tableName}` WHERE id = ?");
$stmt->bind_param("i", $id);

if ($stmt->execute()) {
    if ($stmt->affected_rows > 0) {
        echo json_encode([
            "status" => "success",
            "message" => "Xóa sinh viên thành công!",
            "id" => $id
        ]);
    } else {
        echo json_encode([
            "status" => "warning",
            "message" => "Không tìm thấy sinh viên có ID = " . $id
        ]);
    }
} else {
    http_response_code(500);
    echo json_encode([
        "status" => "error",
        "message" => "Lỗi xóa sinh viên: " . $stmt->error
    ]);
}

$stmt->close();
$conn->close();
?>

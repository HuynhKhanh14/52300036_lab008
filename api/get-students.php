<?php
require_once 'connection.php';

$tableName = getTableName($conn);
$sql = "SELECT id, name, email, phone FROM `{$tableName}` ORDER BY id ASC";
$result = $conn->query($sql);

$students = [];

if ($result) {
    while ($row = $result->fetch_assoc()) {
        $students[] = [
            "id" => (int)$row['id'],
            "name" => $row['name'],
            "email" => $row['email'],
            "phone" => $row['phone']
        ];
    }

    echo json_encode([
        "status" => "success",
        "data" => $students
    ]);
} else {
    http_response_code(500);
    echo json_encode([
        "status" => "error",
        "message" => "Lỗi truy vấn: " . $conn->error
    ]);
}

$conn->close();
?>

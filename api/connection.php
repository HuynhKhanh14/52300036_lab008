<?php
// Cấu hình kết nối MySQL cho XAMPP
// Host mặc định: localhost (hoặc 127.0.0.1)
// User mặc định: root, Mật khẩu mặc định: rỗng ""
// Database name: students

$host = "localhost";
$username = "root";
$password = "";
$dbname = "students";

header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");
header("Content-Type: application/json; charset=UTF-8");

$conn = new mysqli($host, $username, $password, $dbname);

if ($conn->connect_error) {
    http_response_code(500);
    echo json_encode([
        "status" => "error",
        "message" => "Database connection failed: " . $conn->connect_error
    ]);
    exit();
}

$conn->set_charset("utf8mb4");

// Hàm tự động phát hiện tên bảng là 'student' (số ít) hay 'students' (số nhiều)
function getTableName($conn) {
    $res = $conn->query("SHOW TABLES LIKE 'student'");
    if ($res && $res->num_rows > 0) {
        return "student";
    }
    return "students";
}
?>

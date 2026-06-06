<?php
header("Content-Type: text/plain; charset=utf-8");
header("Access-Control-Allow-Origin: *");

require_once __DIR__ . '/service/PositionService.php';

// Only POST requests are accepted
if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    http_response_code(405);
    exit("Méthode non autorisée");
}

$lat   = $_POST["latitude"]      ?? null;
$lng   = $_POST["longitude"]     ?? null;
$ts    = $_POST["date_position"] ?? date("Y-m-d H:i:s");
$token = $_POST["imei"]          ?? "unknown";

if ($lat === null || $lng === null) {
    http_response_code(400);
    exit("Paramètres manquants : latitude et longitude requis");
}

$position = new Position(null, (float)$lat, (float)$lng, $ts, $token);
(new PositionService())->save($position);

echo "Position enregistrée — " . $ts;
?>

<?php
/**
 * Lightweight PDO factory.
 */
class Connexion {

    private PDO $pdo;

    public function __construct() {
        $dsn = "mysql:host=localhost:3307;dbname=localisation;charset=utf8mb4";
        try {
            $this->pdo = new PDO($dsn, "root", "");
            $this->pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
            $this->pdo->setAttribute(PDO::ATTR_DEFAULT_FETCH_MODE, PDO::FETCH_ASSOC);
        } catch (PDOException $e) {
            http_response_code(500);
            exit(json_encode(["error" => $e->getMessage()]));
        }
    }

    public function getConnection(): PDO {
        return $this->pdo;
    }
}
?>

<?php
require_once __DIR__ . '/../connexion/Connexion.php';
require_once __DIR__ . '/../classe/Position.php';

/**
 * Handles persistence of GPS Position records.
 */
class PositionService {

    private PDO $db;

    public function __construct() {
        $this->db = (new Connexion())->getConnection();
    }

    /**
     * Persist a new GPS fix to the database.
     */
    public function save(Position $pos): void {
        $sql  = "INSERT INTO position (latitude, longitude, date_position, imei)
                 VALUES (:lat, :lng, :ts, :token)";
        $stmt = $this->db->prepare($sql);
        $stmt->execute([
            ':lat'   => $pos->getLatitude(),
            ':lng'   => $pos->getLongitude(),
            ':ts'    => $pos->getRecordedAt(),
            ':token' => $pos->getDeviceToken(),
        ]);
    }

    /**
     * Return all stored positions, newest first.
     */
    public function fetchAll(): array {
        $stmt = $this->db->query(
            "SELECT * FROM position ORDER BY date_position DESC"
        );
        return $stmt->fetchAll();
    }
}
?>

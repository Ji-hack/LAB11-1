<?php
/**
 * Domain model representing a single GPS fix.
 */
class Position {

    private ?int    $id;
    private float   $latitude;
    private float   $longitude;
    private string  $recordedAt;   // renamed from datePosition
    private string  $deviceToken;  // renamed from imei

    public function __construct(
        ?int   $id,
        float  $latitude,
        float  $longitude,
        string $recordedAt,
        string $deviceToken
    ) {
        $this->id          = $id;
        $this->latitude    = $latitude;
        $this->longitude   = $longitude;
        $this->recordedAt  = $recordedAt;
        $this->deviceToken = $deviceToken;
    }

    public function getId()          : ?int   { return $this->id; }
    public function getLatitude()    : float  { return $this->latitude; }
    public function getLongitude()   : float  { return $this->longitude; }
    public function getRecordedAt()  : string { return $this->recordedAt; }
    public function getDeviceToken() : string { return $this->deviceToken; }
}
?>

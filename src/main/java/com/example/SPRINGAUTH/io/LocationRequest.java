package com.example.SPRINGAUTH.io;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LocationRequest {
    private String busId;//the bus number which shall be updated by the bus driver
    private String routeId;
    private double latitude;
    private double longitude;
    private String timestamp;
}

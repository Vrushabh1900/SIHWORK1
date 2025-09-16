package com.example.SPRINGAUTH.Controller;

import com.example.SPRINGAUTH.Service.BusService;
import com.example.SPRINGAUTH.io.LocationRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bus/location")
public class LocationController {
    @Autowired
    private BusService locationService;

    @PostMapping("/update")
    public ResponseEntity<Void> updateLocation(@RequestBody LocationRequest request) {
        locationService.saveLocation(request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/live")
    public ResponseEntity<List<LocationRequest>> getAllLiveLocations() {
        return ResponseEntity.ok(locationService.getAllActiveLocations());
    }

    @GetMapping("/live/{busId}")
    public ResponseEntity<LocationRequest> getBusLocation(@PathVariable String busId) {
        LocationRequest loc = locationService.getLocation(busId);
        if (loc != null) {
            return ResponseEntity.ok(loc);
        }
        return ResponseEntity.notFound().build();
    }
}

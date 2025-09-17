package com.example.SPRINGAUTH.Service;

import com.example.SPRINGAUTH.Models.BusLocationEntity;
import com.example.SPRINGAUTH.Repository.BusRepo;
import com.example.SPRINGAUTH.io.LocationRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@EnableCaching
public class BusService {

    @Autowired
    private BusRepo busRepo;

    @CachePut(value="busLocations", key="#request.busId")
    public void saveLocation(LocationRequest request) {
//        LocationRequest request1=busRepo.findByBusId(request.getBusId()).orElseThrow(()->new RuntimeException(""));
        BusLocationEntity newble=converter1(request);
        busRepo.save(newble);
    }

    @Cacheable(value="busLocations", key="#busId")
    public LocationRequest getLocation(String busId) {
        BusLocationEntity newble=busRepo.findByBusId(busId).orElseThrow(() -> new RuntimeException("bus not found"));
        return converter2(newble);
    }

    public List<LocationRequest> getAllActiveLocations() {
        List<BusLocationEntity> entityList = busRepo.findAll();

        return entityList.stream()
                .map(this::converter2)  // calling your converter2 method on each entity
                .collect(Collectors.toList());
    }

    public BusLocationEntity converter1(LocationRequest request)
    {
       return  BusLocationEntity.builder()
                .busId(request.getBusId())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .routeId(request.getRouteId())
                .timestamp(request.getTimestamp())
                .build();

    }
    public LocationRequest converter2(BusLocationEntity ble)
    {
        return  LocationRequest.builder()
                .busId(ble.getBusId())
                .latitude(ble.getLatitude())
                .longitude(ble.getLongitude())
                .routeId(ble.getRouteId())
                .timestamp(ble.getTimestamp())
                .build();

    }


}

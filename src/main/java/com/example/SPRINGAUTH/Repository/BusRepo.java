package com.example.SPRINGAUTH.Repository;

import com.example.SPRINGAUTH.Models.BusLocationEntity;
import com.example.SPRINGAUTH.io.LocationRequest;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusRepo extends MongoRepository<BusLocationEntity, String >{
   public Optional<BusLocationEntity> findByBusId(String busid);
//    List<BusLocationEntity> findByBusIdOrderByTimestampDesc(String busId);

}

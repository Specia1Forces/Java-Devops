package testtask.shift.shopapi.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import testtask.shift.shopapi.model.hdd.HardDrive;
import testtask.shift.shopapi.repository.HardDriveRepository;

@Service
public class HardDriveServiceImpl implements HardDriveService {
    private final HardDriveRepository hardDriveRepository;

    public HardDriveServiceImpl(HardDriveRepository hardDriveRepository) {
        this.hardDriveRepository = hardDriveRepository;
    }

    @Override
    public Iterable<HardDrive> getAllHardDrives() {
        return hardDriveRepository.findAll();
    }

    @Override
    public HardDrive getHardDrive(long id) {
        return hardDriveRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "HardDrive not found"));
    }

    @Override
    public HardDrive save(HardDrive hardDrive) {
        return hardDriveRepository.save(hardDrive);
    }
}

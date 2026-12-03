package com.campus.smartcampus.config;

import com.campus.smartcampus.model.*;
import com.campus.smartcampus.repository.ResourceRepository;
import com.campus.smartcampus.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedDatabase(UserRepository userRepo, ResourceRepository resourceRepo, PasswordEncoder encoder) {
        return args -> {
            if (!userRepo.existsByEmail("admin@campus.edu")) {
                userRepo.save(new User("Campus Admin", "admin@campus.edu", encoder.encode("admin123"), "ADMIN"));
            }
            if (!userRepo.existsByEmail("student@campus.edu")) {
                userRepo.save(new User("Soha Student", "student@campus.edu", encoder.encode("student123"), "STUDENT"));
            }
            if (resourceRepo.count() == 0) {
                resourceRepo.save(new SeminarHall("Auditorium Hall A", "Main Block, 1st Floor", 150, "Projector, Dolby Audio, Stage"));
                resourceRepo.save(new SeminarHall("Innovation Seminar Room", "CS Block, 3rd Floor", 60, "Smart Board & Video Conferencing"));
                resourceRepo.save(new ComputerLab("AI & ML GPU Lab", "CS Block, 2nd Floor", 40, "RTX Workstations with Linux/Windows"));
                resourceRepo.save(new ComputerLab("DBMS & Networks Lab", "CS Block, 1st Floor", 50, "High-speed LAN & MySQL Servers"));
                resourceRepo.save(new LabEquipment("Raspberry Pi 5 Robotics Kit", "IoT Lab Counter", 5, "Includes sensors, camera module & breadboard"));
                resourceRepo.save(new LabEquipment("Digital Oscilloscope (DSO)", "Electronics Lab", 3, "100MHz 4-Channel Benchtop Oscilloscope"));
            }
        };
    }
}

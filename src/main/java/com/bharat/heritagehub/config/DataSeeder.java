package com.bharat.heritagehub.config;

import com.bharat.heritagehub.entity.*;
import com.bharat.heritagehub.repository.MonumentRepository;
import com.bharat.heritagehub.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.lang.NonNull;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final MonumentRepository monumentRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, MonumentRepository monumentRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.monumentRepository = monumentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedMonuments();
    }

    private void seedUsers() {
        if (userRepository.count() > 0) {
            return;
        }

        userRepository.save(createUser("Admin User", "admin@bharat.com", "admin123", Role.ADMIN));
        userRepository.save(createUser("Cultural Enthusiast", "user@bharat.com", "user123", Role.ENTHUSIAST));
        userRepository.save(createUser("Content Creator", "creator@bharat.com", "creator123", Role.CREATOR));
        userRepository.save(createUser("Tour Guide", "guide@bharat.com", "guide123", Role.GUIDE));
    }

    private void seedMonuments() {
        if (monumentRepository.count() > 0) {
            return;
        }

        List<Monument> monuments = List.of(
                createMonument("Taj Mahal", "Agra, Uttar Pradesh",
                        "A white marble monument built by Shah Jahan for Mumtaz Mahal. Famous for symmetry and marble carvings.",
                        "Nearest airport: Delhi. From Delhi train/car in 3-4 hrs.",
                        "https://images.unsplash.com/photo-1548013146-72479768bada?auto=format&fit=crop&w=1200&q=80"),
                createMonument("Hampi", "Vijayanagara, Karnataka",
                        "Ancient capital of the Vijayanagara Empire known for temples and ruins.",
                        "Nearest airport: Hubballi or Bengaluru. Train to Hospet then road transport.",
                        "https://images.unsplash.com/photo-1620766182966-c6eb5ed2b788?auto=format&fit=crop&w=1200&q=80"),
                createMonument("Qutub Minar", "Delhi",
                        "Tallest brick minaret in the world built in the 12th century.",
                        "Inside Delhi city. Metro, cab, or bus from airport.",
                        "https://lh3.googleusercontent.com/gps-cs-s/AHVAweqGPCSnt83eIta2P_ojs_Oc7YCd8dsBa1yAQgd1GWFhesK0VWon5qkr338MYgYSuz24gCydiUnccXNB-CdYQkYcgPA34kgBsB4TvY72SAN86PWUmuvZECDtFlVBz-8f3rsqo6Xu=s1360-w1360-h1020-rw"),
                createMonument("Ajanta Caves", "Aurangabad, Maharashtra",
                        "Buddhist caves with ancient paintings and sculptures over 2,000 years old.",
                        "Nearest airport: Aurangabad. Bus/taxi from city.",
                        "https://s7ap1.scene7.com/is/image/incredibleindia/ajanta-caves-chhatrapati-sambhaji-nagar-maharashtra-attr-hero-2?qlt=82&ts=1727010576169"),
                createMonument("Konark Sun Temple", "Puri, Odisha",
                        "Temple shaped like the chariot of the Sun God and known for stone carvings.",
                        "Nearest airport: Bhubaneswar. Car/bus in 1.5 hrs.",
                        "https://melangeoftales.com/wp-content/uploads/2020/02/IMG_1116-01-scaled.jpeg"),
                createMonument("Red Fort", "Delhi",
                        "Mughal fort built by Shah Jahan and major Independence Day venue.",
                        "Inside Delhi city. Metro, cab, auto available.",
                        "https://cdn.britannica.com/20/189820-050-D650A54D/Red-Fort-Old-Delhi-India.jpg"),
                createMonument("Amer Fort", "Jaipur, Rajasthan",
                        "Rajput palace-fort with mirror work and mixed architecture.",
                        "Nearest airport: Jaipur. Taxi or bus from city.",
                        "https://www.travelwithcg.com/wp-content/uploads/2021/02/Ganesh-Pol-scaled.jpg"),
                createMonument("Khajuraho Group of Monuments", "Chhatarpur, Madhya Pradesh",
                        "Temple group known for sculptures and carvings, UNESCO heritage site.",
                        "Khajuraho has an airport; road and train routes are also common.",
                        "https://images.travelandleisureasia.com/wp-content/uploads/sites/5/2025/06/25125602/khajuraho-fi.jpeg?tr=w-1200,q-60")
        );

        for (Monument monument : monuments) {
            monumentRepository.save(Objects.requireNonNull(monument));
        }
    }

    private @NonNull User createUser(String name, String email, String rawPassword, Role role) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        return user;
    }

    private @NonNull Monument createMonument(String name, String location, String description, String travelInfo, String imageUrl) {
        Monument monument = new Monument();
        monument.setName(name);
        monument.setLocation(location);
        monument.setDescription(description);
        monument.setTravelInfo(travelInfo);
        monument.setImageUrl(imageUrl);
        monument.setVerified(true);
        return monument;
    }
}

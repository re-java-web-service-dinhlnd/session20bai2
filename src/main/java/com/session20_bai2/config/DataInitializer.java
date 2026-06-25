package com.session20_bai2.config;

import com.session20_bai2.entity.Account;
import com.session20_bai2.entity.Artwork;
import com.session20_bai2.entity.Role;
import com.session20_bai2.repository.AccountRepository;
import com.session20_bai2.repository.ArtworkRepository;
import com.session20_bai2.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
    private final ArtworkRepository artworkRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(AccountRepository accountRepository, RoleRepository roleRepository,
                           ArtworkRepository artworkRepository, PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.roleRepository = roleRepository;
        this.artworkRepository = artworkRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (roleRepository.count() > 0) {
            return;
        }

        Role adminRole = new Role();
        adminRole.setRoleName("ROLE_ADMIN");
        roleRepository.save(adminRole);

        Role artistRole = new Role();
        artistRole.setRoleName("ROLE_ARTIST");
        roleRepository.save(artistRole);

        Account admin = new Account();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setIsActive(true);
        admin.setRoles(Set.of(adminRole));
        accountRepository.save(admin);

        Account artist = new Account();
        artist.setUsername("artist1");
        artist.setPassword(passwordEncoder.encode("artist123"));
        artist.setIsActive(true);
        artist.setRoles(Set.of(artistRole));
        accountRepository.save(artist);

        Account artist2 = new Account();
        artist2.setUsername("artist2");
        artist2.setPassword(passwordEncoder.encode("artist123"));
        artist2.setIsActive(true);
        artist2.setRoles(Set.of(artistRole));
        accountRepository.save(artist2);

        Artwork artwork1 = new Artwork();
        artwork1.setTitle("Starry Night");
        artwork1.setDescription("A famous painting by Van Gogh");
        artwork1.setIsPublished(true);
        artwork1.setOwner(artist);
        artworkRepository.save(artwork1);

        Artwork artwork2 = new Artwork();
        artwork2.setTitle("Mona Lisa");
        artwork2.setDescription("A portrait by Leonardo da Vinci");
        artwork2.setIsPublished(true);
        artwork2.setOwner(artist2);
        artworkRepository.save(artwork2);

        Artwork artwork3 = new Artwork();
        artwork3.setTitle("Draft Artwork");
        artwork3.setDescription("An unpublished draft by artist1");
        artwork3.setIsPublished(false);
        artwork3.setOwner(artist);
        artworkRepository.save(artwork3);

        Artwork artwork4 = new Artwork();
        artwork4.setTitle("Hidden Masterpiece");
        artwork4.setDescription("An unpublished work by artist2");
        artwork4.setIsPublished(false);
        artwork4.setOwner(artist2);
        artworkRepository.save(artwork4);
    }
}

package com.netflixclone.config;

import com.netflixclone.model.AppUser;
import com.netflixclone.model.Episode;
import com.netflixclone.model.Genre;
import com.netflixclone.model.Person;
import com.netflixclone.model.Title;
import com.netflixclone.model.Person.PersonRole;
import com.netflixclone.model.Title.TitleType;
import com.netflixclone.repository.AppUserRepository;
import com.netflixclone.repository.EpisodeRepository;
import com.netflixclone.repository.GenreRepository;
import com.netflixclone.repository.PersonRepository;
import com.netflixclone.repository.TitleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initAdminUser(AppUserRepository userRepository,
                                           PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.existsByUsername("admin")) {
                return;
            }

            AppUser admin = new AppUser(
                    "admin",
                    "admin@example.com",
                    passwordEncoder.encode("admin123"),
                    AppUser.Role.ADMIN
            );

            userRepository.save(admin);

            System.out.println("=== Администратор создан ===");
            System.out.println("Логин: admin");
            System.out.println("Пароль: admin123");
        };
    }

    @Bean
    CommandLineRunner initData(GenreRepository genreRepo, PersonRepository personRepo,
                               TitleRepository titleRepo, EpisodeRepository episodeRepo) {
        return args -> {
            if (genreRepo.count() > 0)
                return; // skip if data already loaded

            // Genres
            Genre action = genreRepo.save(new Genre("Боевик"));
            Genre drama = genreRepo.save(new Genre("Драма"));
            genreRepo.save(new Genre("Комедия"));
            Genre scifi = genreRepo.save(new Genre("Фантастика"));
            Genre thriller = genreRepo.save(new Genre("Триллер"));
            genreRepo.save(new Genre("Ужасы"));
            genreRepo.save(new Genre("Романтика"));
            Genre adventure = genreRepo.save(new Genre("Приключения"));

            // Persons
            Person dicaprio = personRepo.save(new Person("Леонардо ДиКаприо", PersonRole.ACTOR, null));
            Person hardy = personRepo.save(new Person("Том Харди", PersonRole.ACTOR, null));
            personRepo.save(new Person("Скарлетт Йоханссон", PersonRole.ACTOR, null));
            personRepo.save(new Person("Марго Робби", PersonRole.ACTOR, null));
            Person nolan = personRepo.save(new Person("Кристофер Нолан", PersonRole.DIRECTOR, null));
            personRepo.save(new Person("Квентин Тарантино", PersonRole.DIRECTOR, null));
            personRepo.save(new Person("Мартин Скорсезе", PersonRole.DIRECTOR, null));

            // Films
            Title inception = new Title();
            inception.setName("Начало");
            inception.setType(TitleType.FILM);
            inception.setDescription(
                    "Вор, который крадет корпоративные секреты через использование технологии разделения снов, получает обратную задачу - внедрить идею в сознание.");
            inception.setShortDescription("Путешествие в мир снов");
            inception.setYear(2010);
            inception.setReleaseDate(LocalDate.of(2010, 7, 16));
            inception.setPosterUrl("https://image.tmdb.org/t/p/w500/oYuLEt3zVCKq57qu2F8dT7NIa6f.jpg");
            inception.setBackdropUrl("https://image.tmdb.org/t/p/original/8ZTVqvKDQ8emSGUEMjsS4yHAwrp.jpg");
            inception.setRating(8.8);
            inception.setPopularityScore(95);
            inception.setAgeRating("PG-13");
            inception.setCountry("США");
            inception.setDurationMinutes(148);
            inception.setIsFeatured(true);
            inception.setIsTop10(true);
            inception.setViewCount(1000000L);
            inception.setGenres(Set.of(action, scifi));
            inception.setPersons(Set.of(dicaprio, hardy, nolan));
            inception.setLanguages(Set.of("Английский", "Русский"));
            titleRepo.save(inception);

            Title darkKnight = new Title();
            darkKnight.setName("Тёмный рыцарь");
            darkKnight.setType(TitleType.FILM);
            darkKnight.setDescription("Бэтмен сталкивается с анархистом Джокером, который создаёт хаос в Готэме.");
            darkKnight.setShortDescription("Бэтмен против Джокера");
            darkKnight.setYear(2008);
            darkKnight.setReleaseDate(LocalDate.of(2008, 7, 18));
            darkKnight.setPosterUrl("https://image.tmdb.org/t/p/w500/qJ2tW6WMUDux911BytUlFUmeNiT.jpg");
            darkKnight.setBackdropUrl("https://image.tmdb.org/t/p/original/nMKdUUepR0i5zn0y1T4CsSB5ez.jpg");
            darkKnight.setRating(9.0);
            darkKnight.setPopularityScore(98);
            darkKnight.setAgeRating("PG-13");
            darkKnight.setCountry("США");
            darkKnight.setDurationMinutes(152);
            darkKnight.setIsFeatured(false);
            darkKnight.setIsTop10(true);
            darkKnight.setViewCount(1500000L);
            darkKnight.setGenres(Set.of(action, thriller));
            darkKnight.setPersons(Set.of(hardy, nolan));
            darkKnight.setLanguages(Set.of("Английский", "Русский"));
            titleRepo.save(darkKnight);

            Title dune = new Title();
            dune.setName("Дюна");
            dune.setType(TitleType.FILM);
            dune.setDescription(
                    "На фоне межпланетных интриг молодой герой получает дар предвидения и отправляется в опасное путешествие.");
            dune.setShortDescription("Эпическое путешествие на пустынную планету");
            dune.setYear(2021);
            dune.setReleaseDate(LocalDate.of(2021, 10, 22));
            dune.setPosterUrl("https://image.tmdb.org/t/p/w500/d5NXSklXo0qyIYkgV94XAgMIckC.jpg");
            dune.setBackdropUrl("https://image.tmdb.org/t/p/original/jYEW5xZkZk2WTrdbMGAPFuBqbDc.jpg");
            dune.setRating(8.0);
            dune.setPopularityScore(85);
            dune.setAgeRating("PG-13");
            dune.setCountry("США");
            dune.setDurationMinutes(155);
            dune.setIsFeatured(false);
            dune.setIsTop10(true);
            dune.setViewCount(2000000L);
            dune.setGenres(Set.of(scifi, adventure));
            dune.setLanguages(Set.of("Английский", "Русский"));
            titleRepo.save(dune);

            Title joker = new Title();
            joker.setName("Джокер");
            joker.setType(TitleType.FILM);
            joker.setDescription("История о человеке, который стал иконой беспорядка в Готэме.");
            joker.setShortDescription("Рождение злодея");
            joker.setYear(2019);
            joker.setReleaseDate(LocalDate.of(2019, 10, 4));
            joker.setPosterUrl("https://image.tmdb.org/t/p/w500/udDclJoHjfjb8Ekgsd4FDteOkCU.jpg");
            joker.setBackdropUrl("https://image.tmdb.org/t/p/original/n6bUvigpRFqSwmPp1m2YMDNy9TO.jpg");
            joker.setRating(8.4);
            joker.setPopularityScore(88);
            joker.setAgeRating("R");
            joker.setCountry("США");
            joker.setDurationMinutes(122);
            joker.setIsFeatured(false);
            joker.setIsTop10(false);
            joker.setViewCount(1800000L);
            joker.setGenres(Set.of(drama, thriller));
            joker.setLanguages(Set.of("Английский", "Русский"));
            titleRepo.save(joker);

            Title movie1917 = new Title();
            movie1917.setName("1917");
            movie1917.setType(TitleType.FILM);
            movie1917.setDescription(
                    "Двое молодых британских солдат получают невыполнимое задание во время Первой мировой войны.");
            movie1917.setShortDescription("Время – враг, долг – первостепенен");
            movie1917.setYear(2019);
            movie1917.setReleaseDate(LocalDate.of(2019, 12, 25));
            movie1917.setPosterUrl("https://image.tmdb.org/t/p/w500/iZf0KyrE25z1sage4SYFLCCrMi9.jpg");
            movie1917.setBackdropUrl("https://image.tmdb.org/t/p/original/2WgieNR1tGHlpJUsolbVzbUbE1O.jpg");
            movie1917.setRating(8.3);
            movie1917.setPopularityScore(82);
            movie1917.setAgeRating("R");
            movie1917.setCountry("Великобритания");
            movie1917.setDurationMinutes(119);
            movie1917.setIsFeatured(false);
            movie1917.setIsTop10(false);
            movie1917.setViewCount(900000L);
            movie1917.setGenres(Set.of(drama, action));
            movie1917.setLanguages(Set.of("Английский", "Русский"));
            titleRepo.save(movie1917);

            // Series
            Title strangerThings = new Title();
            strangerThings.setName("Очень странные дела");
            strangerThings.setType(TitleType.SERIES);
            strangerThings.setDescription(
                    "В маленьком городке пропадает мальчик, и его друзья обнаруживают странные сверхъестественные события.");
            strangerThings.setShortDescription("Тайны маленького городка");
            strangerThings.setYear(2016);
            strangerThings.setReleaseDate(LocalDate.of(2016, 7, 15));
            strangerThings.setPosterUrl("https://image.tmdb.org/t/p/w500/49WJfeN0moxb9IPfGn8AIqMGskD.jpg");
            strangerThings.setBackdropUrl("https://image.tmdb.org/t/p/original/56v2KjBlYj4VICSxWG3LlAZiz1p.jpg");
            strangerThings.setRating(8.7);
            strangerThings.setPopularityScore(92);
            strangerThings.setAgeRating("PG-13");
            strangerThings.setCountry("США");
            strangerThings.setNumberOfSeasons(4);
            strangerThings.setIsFeatured(false);
            strangerThings.setIsTop10(true);
            strangerThings.setViewCount(2500000L);
            strangerThings.setGenres(Set.of(drama, scifi));
            strangerThings.setLanguages(Set.of("Английский", "Русский"));
            strangerThings = titleRepo.save(strangerThings);

            // Episodes for Stranger Things
            Episode ep1 = new Episode();
            ep1.setTitle(strangerThings);
            ep1.setSeasonNumber(1);
            ep1.setEpisodeNumber(1);
            ep1.setName("Исчезновение Уилла Байерса");
            ep1.setDescription("Мальчик исчезает, а его друзья начинают поиски");
            ep1.setDurationMinutes(50);
            episodeRepo.save(ep1);

            Episode ep2 = new Episode();
            ep2.setTitle(strangerThings);
            ep2.setSeasonNumber(1);
            ep2.setEpisodeNumber(2);
            ep2.setName("Девочка из ниоткуда");
            ep2.setDescription("Поиски продолжаются, появляется загадочная девочка");
            ep2.setDurationMinutes(48);
            episodeRepo.save(ep2);

            Title got = new Title();
            got.setName("Игра престолов");
            got.setType(TitleType.SERIES);
            got.setDescription("Благородные семьи борются за контроль над Железным троном.");
            got.setShortDescription("Зима близко");
            got.setYear(2011);
            got.setReleaseDate(LocalDate.of(2011, 4, 17));
            got.setPosterUrl("https://image.tmdb.org/t/p/w500/1XS1oqL89opfnbLl8WnZY1O1uJx.jpg");
            got.setBackdropUrl("https://image.tmdb.org/t/p/original/suopoADq0k8YZr4dQXcU6pToj6s.jpg");
            got.setRating(9.3);
            got.setPopularityScore(96);
            got.setAgeRating("18+");
            got.setCountry("США");
            got.setNumberOfSeasons(8);
            got.setIsFeatured(false);
            got.setIsTop10(true);
            got.setViewCount(5000000L);
            got.setGenres(Set.of(drama, adventure));
            got.setLanguages(Set.of("Английский", "Русский"));
            titleRepo.save(got);

            Title witcher = new Title();
            witcher.setName("Ведьмак");
            witcher.setType(TitleType.SERIES);
            witcher.setDescription("Ведьмак Геральт из Ривии охотится на монстров и ищет своё предназначение.");
            witcher.setShortDescription("Бросок монеты ведьмаку");
            witcher.setYear(2019);
            witcher.setReleaseDate(LocalDate.of(2019, 12, 20));
            witcher.setPosterUrl("https://image.tmdb.org/t/p/w500/7vjaCdMw15FEbXyLQTVa04URsPm.jpg");
            witcher.setBackdropUrl("https://image.tmdb.org/t/p/original/jBJWaqoSCiARWtfV0GlqHrcdiJq.jpg");
            witcher.setRating(8.2);
            witcher.setPopularityScore(87);
            witcher.setAgeRating("18+");
            witcher.setCountry("США");
            witcher.setNumberOfSeasons(3);
            witcher.setIsFeatured(false);
            witcher.setIsTop10(false);
            witcher.setViewCount(3000000L);
            witcher.setGenres(Set.of(action, adventure));
            witcher.setLanguages(Set.of("Английский", "Русский"));
            titleRepo.save(witcher);

            Title mandalorian = new Title();
            mandalorian.setName("Мандалорец");
            mandalorian.setType(TitleType.SERIES);
            mandalorian.setDescription("Одинокий охотник за головами путешествует по галактике после падения Империи.");
            mandalorian.setShortDescription("Это путь");
            mandalorian.setYear(2019);
            mandalorian.setReleaseDate(LocalDate.of(2019, 11, 12));
            mandalorian.setPosterUrl("https://image.tmdb.org/t/p/w500/sWgBv7LV2PRoQgkxwlibdGXKz1S.jpg");
            mandalorian.setBackdropUrl("https://image.tmdb.org/t/p/original/9ijMGlJKqcslswWUzTEwScm82Gs.jpg");
            mandalorian.setRating(8.7);
            mandalorian.setPopularityScore(90);
            mandalorian.setAgeRating("PG-13");
            mandalorian.setCountry("США");
            mandalorian.setNumberOfSeasons(3);
            mandalorian.setIsFeatured(false);
            mandalorian.setIsTop10(false);
            mandalorian.setViewCount(2200000L);
            mandalorian.setGenres(Set.of(scifi, adventure));
            mandalorian.setLanguages(Set.of("Английский", "Русский"));
            titleRepo.save(mandalorian);

            System.out.println("=== Данные загружены! ===");
            System.out.println("Жанров: " + genreRepo.count());
            System.out.println("Персон: " + personRepo.count());
            System.out.println("Тайтлов: " + titleRepo.count());
            System.out.println("Эпизодов: " + episodeRepo.count());
        };
    }
}

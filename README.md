## Spotify Clone Application

This project is a backend application developed with Spring Boot that mimics some of the core functionalities of Spotify. It serves as a complete platform for managing users, artists, albums, songs, and playlists, with a secure authentication system based on JWT.

### Core Features
- Full user and artist registration system with email verification.

- Secure API endpoints using JWT (JSON Web Token) for authentication and role-based access control (USER, ARTIST, ADMIN).

- Functionality for artists to create, update, and delete their own albums and songs.

- Functionality for users to create and manage personal playlists, which can be public or private.

- Song searching capabilities and tracking of user listening history.

- Recommendation features, including automatically generated "Suggested Playlists" based on listening habits and "Similar Artists" suggestions.


- A complete admin panel for managing all users, artists, and their content across the platform.

- A scheduled task that runs weekly to generate reports on each artist's monthly listener count.
- - - 

## Tech Stack
- Java 17 

- Spring Boot 

- Spring Web, Spring Data JPA, Spring Security 

- Maven 

- PostgreSQL 

- JWT (jjwt library) 

- SpringDoc OpenAPI (for Swagger UI) 

- - - 

## how to test application:
1. create DB by name :  "spotify_db" ; 
2. set your db password in .Yml file;
3. ddl-auto: "create" change by "update" to do not lost data(user/artist accounts, playlists ect..)
4. set JWT_SECRET : minimum 64 symbol;
5. email verify for sign up and login:
- set MAIL_USERNAME and MAIL_PASSWORD: there is instruction how to generate google app 16 symbol password: 
  - https://support.google.com/accounts/answer/185833?authuser=1
6. you can login as a admin:
-               username : admin ; 
-               password: admin123 ;
7. also you can sign up as artist or customer. verify your mail, and login. 

# all endpoints:
<img width="1421" height="627" alt="user controller" src="https://github.com/user-attachments/assets/daae44c3-6994-4ea0-8910-a381bed2d57b" />
<img width="1429" height="516" alt="ARTIST MANAGEMENT CONTROLLER" src="https://github.com/user-attachments/assets/4adcf0b4-d7bc-4b99-962f-3f8392bb7164" />
<img width="1436" height="506" alt="auth controller   song controller" src="https://github.com/user-attachments/assets/20408141-6f1a-49ab-b70a-42cd3e4be3bf" />
<img width="1440" height="612" alt="other controllers" src="https://github.com/user-attachments/assets/ec5def9f-9225-4fd2-8b51-e3f5c76aa16d" />
<img width="1418" height="629" alt="ADMIN -(user, coontent)" src="https://github.com/user-attachments/assets/049b62c1-edf3-4ada-aef0-aa1fa9cd8080" />
<img width="1424" height="449" alt="other controller 2" src="https://github.com/user-attachments/assets/3389703c-f665-4e77-ab76-34674fa8843e" />


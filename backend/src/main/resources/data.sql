INSERT INTO users (name, second_name, email, date_of_birth, date_of_registration, password, role, balance)
VALUES
    ('John', 'Doe', 'johndoe@example.com', '1990-01-01', '2024-10-02', '$2a$10$fVKfcc47q6lrNbeXangjYeY000dmjdjkdBxEOilqhapuTO5ZH0co2', 'FREE',0),
    ('Maria', 'Teresa', 'mteresa@example.com', '2000-04-04', '2018-10-02', '$2a$10$fVKfcc47q6lrNbeXangjYeY000dmjdjkdBxEOilqhapuTO5ZH0co2', 'PREMIUM',100),
    ('Adam', 'Koome', 'akoome@example.com', '1970-06-18', '2010-10-02', '$2a$10$fVKfcc47q6lrNbeXangjYeY000dmjdjkdBxEOilqhapuTO5ZH0co2', 'ADMIN',999),
    ('AlbumCreator', 'AlbumCreator', 'creator@example.com', '1970-06-18', '2010-10-02', '$2a$10$fVKfcc47q6lrNbeXangjYeY000dmjdjkdBxEOilqhapuTO5ZH0co2', 'ADMIN',999);

INSERT INTO album (beginning_date, ending_date, is_public, name, user_id)
VALUES ('2014-10-02','2054-10-02',true,'Album 1','creator@example.com'),
       ('2014-10-02','2054-10-02',true,'Album 2','creator@example.com');

INSERT INTO forum (album_id)
VALUES (1),
       (2);

INSERT INTO section (description,name,section_number,album_id)
VALUES ('Description 1','Section 1',1,1),
       ('Description 2','Section 2',2,1),
         ('Description 3','Section 3',1,2),
         ('Description 4','Section 4',2,2);

INSERT INTO sticker (description,image,title,type,sticker_number,section_number,album_id)
VALUES   ('Description 1','sticker1.jpg','Sticker 1','RARE',1,1,1),
         ('Description 2','sticker2.jpg','Sticker 2','RARE',2,1,1),
         ('Description 3','sticker3.jpg','Sticker 3','VERY_RARE',3,1,1),
         ('Description 4','sticker4.jpg','Sticker 4','VERY_RARE',4,1,1),
         ('Description 5','sticker5.jpg','Sticker 5','VERY_RARE',5,1,1),
         ('Description 6','sticker6.jpg','Sticker 6','EPIC',1,2,1),
         ('Description 7','sticker7.jpg','Sticker 7','EPIC',2,2,1),
         ('Description 8','sticker8.jpg','Sticker 8','LEGENDARY',3,2,1),
         ('Description 9','sticker9.jpg','Sticker 9','LEGENDARY',4,2,1),
         ('Description 10','sticker10.jpg','Sticker 10','LEGENDARY',5,2,1),
         ('Description 11', 'sticker11.jpg', 'Sticker 11', 'RARE',1,1,2),
         ('Description 12', 'sticker12.jpg', 'Sticker 12', 'RARE',2,1,2),
         ('Description 13', 'sticker13.jpg', 'Sticker 13', 'VERY_RARE',3,1,2),
         ('Description 14', 'sticker14.jpg', 'Sticker 14', 'VERY_RARE',4,1,2),
         ('Description 15', 'sticker15.jpg', 'Sticker 15', 'VERY_RARE',5,1,2),
         ('Description 16', 'sticker16.jpg', 'Sticker 16', 'EPIC',1,2,2),
         ('Description 17', 'sticker17.jpg', 'Sticker 17', 'EPIC',2,2,2),
         ('Description 18', 'sticker18.jpg', 'Sticker 18', 'LEGENDARY',3,2,2),
         ('Description 19', 'sticker19.jpg', 'Sticker 19', 'LEGENDARY',4,2,2),
         ('Description 20', 'sticker20.jpg', 'Sticker 20', 'LEGENDARY',5,2,2);

INSERT INTO collection (album_id,user_email)
values
    (1,'johndoe@example.com'),
    (1,'mteresa@example.com'),
    (1,'akoome@example.com'),
    (2,'johndoe@example.com'),
    (2,'mteresa@example.com'),
    (2,'akoome@example.com');

INSERT INTO collected_sticker (blocked, album_id, collection_album_id, section_number, sticker_number, user_email, date_of_acquisition, original_owner_email)
VALUES
    (true, 1, 1, 1, 1, 'johndoe@example.com', '2024-11-30', 'creator@example.com'),
    (false, 1, 1, 1, 1, 'johndoe@example.com', '2024-11-30', 'creator@example.com'),
    (true, 1, 1, 1, 2, 'johndoe@example.com', '2024-11-30', 'creator@example.com'),
    (false, 1, 1, 1, 2, 'johndoe@example.com', '2024-11-30', 'creator@example.com'),
    (true, 1, 1, 1, 3, 'johndoe@example.com', '2024-11-30', 'creator@example.com'),
    (false, 1, 1, 1, 3, 'johndoe@example.com', '2024-11-30', 'creator@example.com'),
    (true, 1, 1, 1, 4, 'johndoe@example.com', '2024-11-30', 'creator@example.com'),
    (false, 1, 1, 1, 4, 'johndoe@example.com', '2024-11-30', 'creator@example.com'),
    (true, 1, 1, 1, 5, 'johndoe@example.com', '2024-11-30', 'creator@example.com'),
    (false, 1, 1, 1, 5, 'johndoe@example.com', '2024-11-30', 'creator@example.com'),
    (true, 1, 1, 2, 1, 'akoome@example.com', '2024-11-30', 'creator@example.com'),
    (false, 1, 1, 2, 1, 'akoome@example.com', '2024-11-30', 'creator@example.com'),
    (true, 1, 1, 2, 2, 'akoome@example.com', '2024-11-30', 'creator@example.com'),
    (false, 1, 1, 2, 2, 'akoome@example.com', '2024-11-30', 'creator@example.com'),
    (true, 1, 1, 2, 3, 'akoome@example.com', '2024-11-30', 'creator@example.com'),
    (false, 1, 1, 2, 3, 'akoome@example.com', '2024-11-30', 'creator@example.com'),
    (true, 1, 1, 2, 4, 'akoome@example.com', '2024-11-30', 'creator@example.com'),
    (false, 1, 1, 2, 4, 'akoome@example.com', '2024-11-30', 'creator@example.com'),
    (true, 1, 1, 2, 5, 'akoome@example.com', '2024-11-30', 'creator@example.com'),
    (false, 1, 1, 2, 5, 'akoome@example.com', '2024-11-30', 'creator@example.com'),
    (true, 2, 2, 1, 1, 'mteresa@example.com', '2024-11-30', 'creator@example.com'),
    (false, 2, 2, 1, 1, 'mteresa@example.com', '2024-11-30', 'creator@example.com'),
    (true, 2, 2, 1, 2, 'mteresa@example.com', '2024-11-30', 'creator@example.com'),
    (false, 2, 2, 1, 2, 'mteresa@example.com', '2024-11-30', 'creator@example.com'),
    (true, 2, 2, 1, 3, 'mteresa@example.com', '2024-11-30', 'creator@example.com'),
    (false, 2, 2, 1, 3, 'mteresa@example.com', '2024-11-30', 'creator@example.com'),
    (true, 2, 2, 1, 4, 'mteresa@example.com', '2024-11-30', 'creator@example.com'),
    (false, 2, 2, 1, 4, 'mteresa@example.com', '2024-11-30', 'creator@example.com'),
    (true, 2, 2, 1, 5, 'mteresa@example.com', '2024-11-30', 'creator@example.com'),
    (false, 2, 2, 1, 5, 'mteresa@example.com', '2024-11-30', 'creator@example.com');


INSERT INTO forum_follower (forum_id, follower_email)
VALUES
    (1, 'johndoe@example.com'),
    (1, 'mteresa@example.com'),
    (1, 'akoome@example.com'),
    (2, 'johndoe@example.com'),
    (2, 'mteresa@example.com'),
    (2, 'akoome@example.com');

INSERT INTO forum_message (date_sent, receiver_id, content, user_email)
VALUES
    ('2024-12-01 10:00:00', 1, 'Hello everyone! Excited to join this forum.', 'johndoe@example.com'),
    ('2024-12-01 11:30:00', 1, 'Does anyone have tips for completing Album 1?', 'mteresa@example.com'),
    ('2024-12-01 12:00:00', 1, 'I can trade stickers for Album 1.', 'akoome@example.com'),
    ('2024-12-01 14:15:00', 2, 'Album 2 is my favorite so far!', 'johndoe@example.com'),
    ('2024-12-01 15:45:00', 2, 'Looking for epic stickers for Album 2.', 'mteresa@example.com'),
    ('2024-12-01 16:30:00', 2, 'I have extras for Album 2. Let me know if interested.', 'akoome@example.com');

INSERT INTO direct_message (one_time, read, date_sent, content, receiver_email, user_email)
VALUES
    (true, false, '2024-12-01 10:00:00', 'Hello, how are you?', 'mteresa@example.com', 'johndoe@example.com'),
    (false, true, '2024-12-01 10:15:00', 'I am doing great! How about you?', 'johndoe@example.com', 'mteresa@example.com'),
    (true, false, '2024-12-01 11:00:00', 'Are you still trading stickers?', 'akoome@example.com', 'johndoe@example.com'),
    (true, false, '2024-12-01 11:20:00', 'Yes, I have a few extras.', 'johndoe@example.com', 'akoome@example.com'),
    (false, true, '2024-12-01 11:45:00', 'Great! Let’s connect later.', 'johndoe@example.com', 'akoome@example.com'),
    (true, false, '2024-12-01 12:30:00', 'Thanks for the trade!', 'mteresa@example.com', 'johndoe@example.com');

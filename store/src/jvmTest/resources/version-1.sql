-- What a phone with schema version 1 holds. Written once, on 2026-12-19, by the store of release
-- 0.2.0, and never regenerated: it stands for the data in people's hands (match-storage spec,
-- "Saved data survives app updates"). MigrationTest runs it on a copy of databases/1.db.
--
-- * Profiles: Paul and Max.
-- * A finished Match, Paul against Max: 101, First to 2 Sets of 1 Leg, Master Out, Max starts.
--   Paul wins both Sets, the second after a mis-tapped 5 that is undone.
-- * An open Match, Paul against the Guest "Onkel Udo": 101, First to 2 Legs, Double Out, Starter
--   by Bull-off. Udo's mis-tapped 5 is undone, Paul busts on 2, and Udo has thrown two Darts.

INSERT INTO profiles(id,name,name_key,created_at) VALUES('0cdc5452-b615-4e3f-9615-18b6b2f7aa4d','Max','max',1797588000000);
INSERT INTO profiles(id,name,name_key,created_at) VALUES('1b6d9ae5-8bd1-4396-ab7f-56707ef3843b','Paul','paul',1797588000000);

INSERT INTO matches(id,start_score,legs_to_win,sets_to_win,in_rule,out_rule,starter_side,starter_found_by,started_at,last_played_at,phase) VALUES('b41e6da4-5f8c-41e5-aae3-5e2672a8ca44',101,1,2,'straight','master','B','draw',1797588000000,1797588071953,'finished');
INSERT INTO matches(id,start_score,legs_to_win,sets_to_win,in_rule,out_rule,starter_side,starter_found_by,started_at,last_played_at,phase) VALUES('fd3d5bce-8870-4761-bfb6-954571048fc7',101,2,NULL,'straight','double','A','bull_off',1797588671953,1797588725835,'in_progress');

INSERT INTO match_sides(match_id,position,side_id,player_id,profile_id,guest_name) VALUES('b41e6da4-5f8c-41e5-aae3-5e2672a8ca44',0,'A','1b6d9ae5-8bd1-4396-ab7f-56707ef3843b','1b6d9ae5-8bd1-4396-ab7f-56707ef3843b',NULL);
INSERT INTO match_sides(match_id,position,side_id,player_id,profile_id,guest_name) VALUES('b41e6da4-5f8c-41e5-aae3-5e2672a8ca44',1,'B','0cdc5452-b615-4e3f-9615-18b6b2f7aa4d','0cdc5452-b615-4e3f-9615-18b6b2f7aa4d',NULL);
INSERT INTO match_sides(match_id,position,side_id,player_id,profile_id,guest_name) VALUES('fd3d5bce-8870-4761-bfb6-954571048fc7',0,'A','1b6d9ae5-8bd1-4396-ab7f-56707ef3843b','1b6d9ae5-8bd1-4396-ab7f-56707ef3843b',NULL);
INSERT INTO match_sides(match_id,position,side_id,player_id,profile_id,guest_name) VALUES('fd3d5bce-8870-4761-bfb6-954571048fc7',1,'B','4d2f1d61-7d44-46e8-9ef5-ed989c1d4c91',NULL,'Onkel Udo');

INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('b41e6da4-5f8c-41e5-aae3-5e2672a8ca44',0,'dart',20,'single','board',-120,1505,1797588002407);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('b41e6da4-5f8c-41e5-aae3-5e2672a8ca44',1,'dart',5,'single','board',-433,1346,1797588004160);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('b41e6da4-5f8c-41e5-aae3-5e2672a8ca44',2,'dart',0,'single','board',-1189,1370,1797588011670);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('b41e6da4-5f8c-41e5-aae3-5e2672a8ca44',3,'dart',17,'treble','board',336,-942,1797588019490);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('b41e6da4-5f8c-41e5-aae3-5e2672a8ca44',4,'dart',25,'double','board',-17,-7,1797588025871);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('b41e6da4-5f8c-41e5-aae3-5e2672a8ca44',5,'dart',20,'treble','board',-117,1037,1797588030215);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('b41e6da4-5f8c-41e5-aae3-5e2672a8ca44',6,'dart',1,'single','board',493,1436,1797588036085);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('b41e6da4-5f8c-41e5-aae3-5e2672a8ca44',7,'dart',25,'single','board',-86,71,1797588037590);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('b41e6da4-5f8c-41e5-aae3-5e2672a8ca44',8,'dart',19,'single','board',-522,-1318,1797588043494);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('b41e6da4-5f8c-41e5-aae3-5e2672a8ca44',9,'dart',3,'double','board',-38,-1666,1797588045546);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('b41e6da4-5f8c-41e5-aae3-5e2672a8ca44',10,'dart',12,'single','board',-700,1180,1797588051638);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('b41e6da4-5f8c-41e5-aae3-5e2672a8ca44',11,'dart',5,'single','board',-511,1218,1797588059538);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('b41e6da4-5f8c-41e5-aae3-5e2672a8ca44',12,'undo',NULL,NULL,NULL,NULL,NULL,1797588064226);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('b41e6da4-5f8c-41e5-aae3-5e2672a8ca44',13,'dart',5,'treble','board',-411,908,1797588067817);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('b41e6da4-5f8c-41e5-aae3-5e2672a8ca44',14,'confirm',NULL,NULL,NULL,NULL,NULL,1797588071953);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('fd3d5bce-8870-4761-bfb6-954571048fc7',0,'dart',20,'treble','board',77,1047,1797588680220);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('fd3d5bce-8870-4761-bfb6-954571048fc7',1,'dart',20,'single','board',-191,1509,1797588685259);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('fd3d5bce-8870-4761-bfb6-954571048fc7',2,'dart',19,'single','board',-331,-1333,1797588687032);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('fd3d5bce-8870-4761-bfb6-954571048fc7',3,'dart',5,'single','board',-261,1220,1797588688694);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('fd3d5bce-8870-4761-bfb6-954571048fc7',4,'undo',NULL,NULL,NULL,NULL,NULL,1797588695609);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('fd3d5bce-8870-4761-bfb6-954571048fc7',5,'dart',19,'treble','board',-403,-974,1797588704439);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('fd3d5bce-8870-4761-bfb6-954571048fc7',6,'dart',4,'single','board',990,916,1797588710377);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('fd3d5bce-8870-4761-bfb6-954571048fc7',7,'dart',0,'single','board',-393,-1933,1797588712445);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('fd3d5bce-8870-4761-bfb6-954571048fc7',8,'dart',1,'single','board',593,1300,1797588716892);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('fd3d5bce-8870-4761-bfb6-954571048fc7',9,'dart',0,'single','board',1191,1362,1797588723483);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('fd3d5bce-8870-4761-bfb6-954571048fc7',10,'dart',20,'single','board',-147,1339,1797588725835);

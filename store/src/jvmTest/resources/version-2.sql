-- What a phone with schema version 2 holds. Written once, on 2026-12-20, by the debug build of commit
-- 7e30f8d, the last one before the colours, and never regenerated (match-storage spec, "From a build
-- with the Keypad"). MigrationTest runs it on a copy of databases/2.db.
--
-- * Profiles: Paul and Max.
-- * An open Match, Paul against Max: 301, First to 2 Legs, Double Out, Max starts. Max threw T20 and
--   18 on the board and T19 on the Keypad, and Paul has thrown T20 on the Keypad.
-- * The Keypad is remembered as the input method.

INSERT INTO profiles(id,name,name_key,created_at) VALUES('fd0b4f2c-43b2-458b-9f8a-009aecdf41b7','Paul','paul',1797775398301);
INSERT INTO profiles(id,name,name_key,created_at) VALUES('1f4d92d0-3abe-4633-8f2f-bc245f1286a6','Max','max',1797775398301);

INSERT INTO matches(id,start_score,legs_to_win,sets_to_win,in_rule,out_rule,starter_side,starter_found_by,started_at,last_played_at,phase) VALUES('206681c6-9e21-4500-93bc-cdfc2bd753b8',301,2,NULL,'straight','double','B','draw',1797775398301,1797775620345,'in_progress');

INSERT INTO match_sides(match_id,position,side_id,player_id,profile_id,guest_name) VALUES('206681c6-9e21-4500-93bc-cdfc2bd753b8',0,'A','fd0b4f2c-43b2-458b-9f8a-009aecdf41b7','fd0b4f2c-43b2-458b-9f8a-009aecdf41b7',NULL);
INSERT INTO match_sides(match_id,position,side_id,player_id,profile_id,guest_name) VALUES('206681c6-9e21-4500-93bc-cdfc2bd753b8',1,'B','1f4d92d0-3abe-4633-8f2f-bc245f1286a6','1f4d92d0-3abe-4633-8f2f-bc245f1286a6',NULL);

INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('206681c6-9e21-4500-93bc-cdfc2bd753b8',0,'dart',20,'treble','board',0,1017,1797775401892);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('206681c6-9e21-4500-93bc-cdfc2bd753b8',1,'dart',18,'single','board',719,1349,1797775402205);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('206681c6-9e21-4500-93bc-cdfc2bd753b8',2,'dart',19,'treble','keypad',NULL,NULL,1797775412622);
INSERT INTO intents(match_id,seq,kind,segment,ring,input,x,y,at) VALUES('206681c6-9e21-4500-93bc-cdfc2bd753b8',3,'dart',20,'treble','keypad',NULL,NULL,1797775620345);

INSERT INTO settings(key,value) VALUES('input_method','keypad');

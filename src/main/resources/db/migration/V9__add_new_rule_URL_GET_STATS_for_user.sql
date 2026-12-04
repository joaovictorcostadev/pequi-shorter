BEGIN;

INSERT INTO rules ("name")
VALUES ('URL_GET_STATS');

INSERT INTO group_rule (group_id, rule_id)
VALUES (
           (SELECT id FROM groups WHERE "name" = 'USER'),
           (SELECT id FROM rules WHERE "name" = 'URL_GET_STATS')
       );

COMMIT;
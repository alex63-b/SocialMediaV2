CREATE TABLE IF NOT EXISTS users (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name  VARCHAR(50) NOT NULL,
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL
);

-- o prietenie (id1, id2) se salveaza o singura data, cu id1 < id2
CREATE TABLE IF NOT EXISTS friendships (
    id1 BIGINT REFERENCES users (id) ON DELETE CASCADE,
    id2 BIGINT REFERENCES users (id) ON DELETE CASCADE,
    friendshipDate TIMESTAMP,
    PRIMARY KEY (id1, id2),
    CHECK (id1 < id2)
    );

CREATE TABLE IF NOT EXISTS friend_requests (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    from_id BIGINT REFERENCES users (id) ON DELETE CASCADE,
    to_id BIGINT REFERENCES users (id) ON DELETE CASCADE,
    status VARCHAR(100),
    date TIMESTAMP
);

CREATE TABLE IF NOT EXISTS messages (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    from_id BIGINT REFERENCES users (id) ON DELETE CASCADE,
    text VARCHAR(200) NOT NULL,
    date TIMESTAMP NOT NULL,
    reply_to BIGINT
);

CREATE TABLE IF NOT EXISTS message_recipients (
    message_id BIGINT REFERENCES messages(id) ON DELETE CASCADE,
    to_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT pk_messages primary key(message_id,to_id)
);

DROP TABLE message_recipients;
DROP TABLE friend_requests;
DROP TABLE friendships;
DROP TABLE users;

SELECT id,first_name,last_name FROM friendships INNER JOIN users ON id1=users.id OR id2=users.id WHERE (id1=2 OR id2=2) AND NOT id=2 ORDER BY id;

SELECT * FROM friend_requests;
SELECT * FROM friendships;
SELECT * FROM users;
SELECT * FROM friend_requests f INNER JOIN users u ON f.to_id=u.id ORDER BY f.id;
SELECT * FROM friendships INNER JOIN users u1 on u1.id = friendships.id1 INNER JOIN users u2 ON u2.id = friendships.id2 ORDER BY id1, id2;

SELECT M.id,U1.id,U1.last_name,U1.first_name,U1.username,U1.password,U2.id,U2.last_name,U2.first_name,M.text,M.date,M.reply_to FROM messages M
    INNER JOIN message_recipients MR ON M.id = MR.message_id
    INNER JOIN users U1 ON M.from_id=U1.id
    INNER JOIN users U2 ON MR.to_id=U2.id ORDER BY M.id,MR.to_id;

SELECT U1.first_name,U1.last_name,M.text,M.date,M2.text FROM messages M
                INNER JOIN message_recipients MR ON M.id = MR.message_id
                INNER JOIN users U1 ON M.from_id=U1.id
                LEFT JOIN messages M2 ON M2.id=M.reply_to WHERE (M.from_id=1 AND MR.to_id=2) OR (M.from_id=2 AND MR.to_id=1) ORDER BY M.date LIMIT 2 OFFSET 0;

SELECT M.id,COUNT(*) FROM messages M INNER JOIN message_recipients MR ON M.id = MR.message_id GROUP BY M.id ORDER BY id;

SELECT id,first_name,last_name,friendshipdate FROM friendships INNER JOIN users ON id1=users.id
WHERE id1=3 AND id2=1
UNION
SELECT id,first_name,last_name,friendshipdate FROM friendships INNER JOIN users ON id2=users.id
WHERE id1=1 AND id2=3;
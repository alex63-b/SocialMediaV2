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

DROP TABLE friend_requests;
DROP TABLE friendships;
DROP TABLE users;

SELECT id,first_name,last_name FROM friendships INNER JOIN users ON id1=users.id OR id2=users.id WHERE (id1=2 OR id2=2) AND NOT id=2 ORDER BY id;

SELECT * FROM friend_requests;
SELECT * FROM friendships;
SELECT * FROM users;
SELECT * FROM friend_requests f INNER JOIN users u ON f.to_id=u.id ORDER BY f.id;
SELECT * FROM friendships INNER JOIN users u1 on u1.id = friendships.id1 INNER JOIN users u2 ON u2.id = friendships.id2 ORDER BY id1, id2
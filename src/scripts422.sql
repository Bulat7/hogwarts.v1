CREATE TABLE car (
    id SERIAL PRIMARY KEY,
    mark TEXT,
    model TEXT,
    cost NUMERIC);
CREATE TABLE person (
    id SERIAL PRIMARY KEY,
    name TEXT,
    age INTEGER,
    has_drivers_license BOOLEAN,
    car_id INTEGER NOT NULL REFERENCES car(id)
);


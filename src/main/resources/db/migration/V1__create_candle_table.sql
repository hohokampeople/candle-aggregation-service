CREATE TABLE candles (
    symbol TEXT NOT NULL,
    interval TEXT NOT NULL,
    time BIGINT NOT NULL,
    open DOUBLE PRECISION,
    high DOUBLE PRECISION,
    low DOUBLE PRECISION,
    close DOUBLE PRECISION,
    volume BIGINT,
    PRIMARY KEY(symbol, interval, time)
);
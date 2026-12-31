CREATE TABLE app_users (
    id UUID PRIMARY KEY,
    phone_number VARCHAR(16) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    verified_at TIMESTAMP WITH TIME ZONE,
    base_fare NUMERIC(12, 2) NOT NULL DEFAULT 0,
    price_per_km NUMERIC(12, 2) NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE phone_verification_codes (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE REFERENCES app_users(id),
    code_hash VARCHAR(100) NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    failed_attempts INTEGER NOT NULL DEFAULT 0 CHECK (failed_attempts BETWEEN 0 AND 5),
    sends_in_window INTEGER NOT NULL DEFAULT 1 CHECK (sends_in_window BETWEEN 1 AND 5),
    send_window_started_at TIMESTAMP WITH TIME ZONE NOT NULL,
    sends_in_day INTEGER NOT NULL DEFAULT 1 CHECK (sends_in_day BETWEEN 1 AND 10),
    send_day_started_at TIMESTAMP WITH TIME ZONE NOT NULL,
    last_sent_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE taxi_rides (
    id UUID PRIMARY KEY,
    owner_id UUID NOT NULL REFERENCES app_users(id),
    distance_km NUMERIC(9, 2) NOT NULL CHECK (distance_km > 0),
    base_fare_snapshot NUMERIC(12, 2) NOT NULL,
    price_per_km_snapshot NUMERIC(12, 2) NOT NULL,
    fare_amount NUMERIC(12, 2) NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_taxi_rides_owner_created
    ON taxi_rides(owner_id, created_at DESC);

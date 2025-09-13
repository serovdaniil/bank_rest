CREATE TABLE user_account (
    id                       UUID                        NOT NULL PRIMARY KEY,
    username                 VARCHAR(255)                NOT NULL,
    password                 VARCHAR(255)                NOT NULL,
    role                     VARCHAR(255)                NOT NULL,
    active                   BOOLEAN                     NOT NULL,
    person_last_name         VARCHAR(255)                NOT NULL,
    person_first_name        VARCHAR(255)                NOT NULL,
    person_middle_name       VARCHAR(255),
    email                    VARCHAR(255)                NOT NULL,
    phone                    VARCHAR(255)                NOT NULL,
    create_timestamp         TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    login_timestamp          TIMESTAMP(6) WITH TIME ZONE,
    password_timestamp       TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    update_timestamp         TIMESTAMP(6) WITH TIME ZONE
);

ALTER TABLE user_account
    ADD CONSTRAINT user_account_role_check CHECK (role IN ('ADMIN', 'CUSTOMER')),
    ADD CONSTRAINT user_account_username_unique UNIQUE (username),
    ADD CONSTRAINT user_account_email_unique UNIQUE (email);

CREATE INDEX idx_user_account_username ON user_account (username);
CREATE INDEX idx_user_account_email ON user_account (email);
CREATE INDEX idx_user_account_phone ON user_account (phone);
CREATE INDEX idx_user_account_role ON user_account (role);

CREATE TABLE bank_card (
    id                         UUID                        NOT NULL PRIMARY KEY,
    owner_id                   UUID                        NOT NULL,
    number                     VARCHAR(255)                NOT NULL,
    expiration_card            VARCHAR(7)                  NOT NULL,
    status                     VARCHAR(255)                NOT NULL,
    balance                    NUMERIC(38, 2)              NOT NULL,
    requested_block            BOOLEAN                     NOT NULL,
    create_timestamp           TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    last_transaction_timestamp TIMESTAMP(6) WITH TIME ZONE
);

ALTER TABLE bank_card
    ADD CONSTRAINT bank_card_status_check CHECK (status IN ('ACTIVE', 'BLOCKED', 'ARCHIVED')),
    ADD CONSTRAINT bank_card_number_unique UNIQUE (number),
    ADD CONSTRAINT fk_bank_card_owner_id FOREIGN KEY (owner_id) REFERENCES user_account (id);

CREATE INDEX idx_bank_card_number ON bank_card (number);
CREATE INDEX idx_bank_card_owner_id ON bank_card (owner_id);
CREATE INDEX idx_bank_card_status ON bank_card (status);

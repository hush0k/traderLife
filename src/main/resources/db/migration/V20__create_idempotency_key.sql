CREATE TABLE idempotency_keys (
                                  user_id    UUID NOT NULL,
                                  idem_key   UUID NOT NULL,
                                  created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
                                  PRIMARY KEY (user_id, idem_key)
);
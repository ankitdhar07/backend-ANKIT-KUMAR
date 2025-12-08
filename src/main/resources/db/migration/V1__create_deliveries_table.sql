CREATE TABLE deliveries (
    id UUID PRIMARY KEY,
    vehicle_id VARCHAR(50) NOT NULL,
    address VARCHAR(500) NOT NULL,
    started_at TIMESTAMP NOT NULL,
    finished_at TIMESTAMP,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_status CHECK (
        status IN ('IN_PROGRESS', 'DELIVERED')
    ),
    CONSTRAINT chk_finished_at_with_delivered CHECK (
        (
            status = 'DELIVERED'
            AND finished_at IS NOT NULL
        )
        OR (
            status = 'IN_PROGRESS'
            AND finished_at IS NULL
        )
    )
);

-- Create indexes for better query performance
CREATE INDEX idx_deliveries_vehicle_id ON deliveries (vehicle_id);

CREATE INDEX idx_deliveries_status ON deliveries (status);

CREATE INDEX idx_deliveries_started_at ON deliveries (started_at);

CREATE INDEX idx_deliveries_created_at ON deliveries (created_at);

COMMENT ON
TABLE deliveries IS 'Stores delivery information for Albert Heijn delivery operations';

COMMENT ON COLUMN deliveries.id IS 'Unique identifier for the delivery';

COMMENT ON COLUMN deliveries.vehicle_id IS 'Identifier of the vehicle making the delivery';

COMMENT ON COLUMN deliveries.address IS 'Delivery address';

COMMENT ON COLUMN deliveries.started_at IS 'Timestamp when the delivery started';

COMMENT ON COLUMN deliveries.finished_at IS 'Timestamp when the delivery was completed (null for in-progress)';

COMMENT ON COLUMN deliveries.status IS 'Current status of the delivery (IN_PROGRESS or DELIVERED)';

COMMENT ON COLUMN deliveries.created_at IS 'Timestamp when the record was created';

COMMENT ON COLUMN deliveries.updated_at IS 'Timestamp when the record was last updated';

COMMENT ON COLUMN deliveries.version IS 'Optimistic locking version number';
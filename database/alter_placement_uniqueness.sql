-- Prevent duplicate placement offers for the same organisation,
-- normalised job profile and application deadline.

CREATE UNIQUE INDEX uq_placement_offer_unique
ON placement (
    organisation_id,
    LOWER(TRIM(profile)),
    application_deadline
)
NULLS NOT DISTINCT;

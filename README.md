# Car Assembly System

This repository is the no-model shared version of the system body.

## What is included

- Frontend and backend source code under `car-assembly-system`
- System settings / basic data maintenance module
- Frontend compatibility display for prediction-related fields
- One incremental database upgrade script for older databases

## What is not included

- `ml-service`
- Thesis / PRD documents
- Full local database dump
- Root-level local startup scripts outside this folder

## Before running

Your existing database can continue to be used.

Please run this upgrade script once on the existing database before starting:

- `sql/upgrade_for_settings_and_prediction_fields.sql`

This script adds the tables and seed data required by:

- system settings
- basic dictionary maintenance
- prediction-related field display compatibility

## Runtime mode

- Prediction service is disabled by default in this shared version.
- No Python model service is required.
- Start frontend and backend the same way as the previous version.

## Notes

- The `work_time_prediction` table is still created so task/statistics queries stay compatible.
- No model data is required; the table can remain empty.
- If the maintainer wants to re-enable the prediction service later, that should be done locally instead of changing the shared default.

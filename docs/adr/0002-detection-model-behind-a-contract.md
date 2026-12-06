# The detection model sits behind a contract, in its own folder

The detection model for Camera input lives in a self-contained `model/` folder of this repository and plugs into the app only through a versioned model contract, defined as a spec in this repository. The app never imports from `model/` and is complete without a model (R20). We keep it in one repository so app and model evolve together while the model is young, and put the contract in between so the model can be retrained, replaced, or split into its own repository later without touching the app.

## Consequences

- Training data and images are never committed.
- Model weights are not stored in git: they are published as GitHub Release assets under their own licence, separate from the app's GPL-3.0-or-later.
- Any change to what the app sends to or expects from the model is a new contract version, not a quiet edit.

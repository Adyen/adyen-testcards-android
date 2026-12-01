## New
- Test cards and credentials now come straight from the Adyen docs ([test card numbers](https://docs.adyen.com/development-resources/test-cards-and-credentials/test-card-numbers) and [alternative payment method credentials](https://docs.adyen.com/development-resources/test-cards-and-credentials/alternative-payment-method-credentials)), adding many cards that were missing.
- All alternative payment methods from the docs are now shown, such as ACH, BACS, BLIK, EPS and Doku Wallet.
- Doku Wallet credentials can now be autofilled.
- The app works fully offline and no longer requires the internet permission.

## Changed
- The app has a new Material 3 design with the Adyen colors, in both light and dark mode.
- Tapping an item now opens the copy menu. In the autofill sheet, tapping an item still fills the form and long pressing opens the copy menu.
- Pull to refresh is removed, because the test data is bundled with the app.
- Existing favorites are kept when updating.

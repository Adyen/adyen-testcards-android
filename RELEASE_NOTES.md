## Installing
Uninstall the previous version before installing this one. Earlier versions were each signed with a different key, so Android can't update them. From this version on, updates install over the previous version and keep your favorites.

## New
- Test cards and credentials now come straight from the Adyen docs ([test card numbers](https://docs.adyen.com/development-resources/test-cards-and-credentials/test-card-numbers) and [alternative payment method credentials](https://docs.adyen.com/development-resources/test-cards-and-credentials/alternative-payment-method-credentials)), adding many cards that were missing.
- All alternative payment methods from the docs are now shown, such as ACH, BACS, BLIK, EPS and Doku Wallet.
- Doku Wallet credentials can now be autofilled.
- The app works fully offline and no longer requires the internet permission.

## Changed
- The app has a new Material 3 design with the Adyen colors, in both light and dark mode.
- Tapping an item now opens the copy menu. In the autofill sheet, tapping an item still fills the form and long pressing opens the copy menu.
- Pull to refresh is removed, because the test data is bundled with the app.
- The app starts faster and scrolls more smoothly.
- The autofill sheet only lists the items that can fill a field of the form.

## Fixed
- Forms without fields to fill, such as a search field, no longer make autofill wait for 5 seconds.
- Web forms with separate expiry month and year fields no longer get the full expiry date in the year field.
- Searching now finds cards by their country regardless of case, such as "nl", and ignores spaces around the search.
- Typing quickly in the search no longer shows the results of an earlier search.
- Favorites changed during a search are now shown correctly in the search results.

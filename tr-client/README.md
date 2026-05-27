# TrClient

This project was generated with [Angular CLI](https://github.com/angular/angular-cli) version 16.2.16.

## Development server

Run `ng serve` for a dev server. Navigate to `http://localhost:4200/`. The application will automatically reload if you change any of the source files.

## Code scaffolding

Run `ng generate component component-name` to generate a new component. You can also use `ng generate directive|pipe|service|class|guard|interface|enum|module`.

## Build

Run `ng build` to build the project. The build artifacts will be stored in the `dist/` directory.

## Running unit tests

Run `ng test` to execute the unit tests via [Karma](https://karma-runner.github.io).

## Running end-to-end tests

Run `ng e2e` to execute the end-to-end tests via a platform of your choice. To use this command, you need to first add a package that implements end-to-end testing capabilities.

## Further help

To get more help on the Angular CLI use `ng help` or go check out the [Angular CLI Overview and Command Reference](https://angular.io/cli) page.

## Tailwind usage in this project

- This application uses Tailwind CSS from `src/styles.css` for utility-first styling.
- Prefer Tailwind utility classes directly in component templates instead of per-component `.css` files.
- If you need reusable patterns, add them to `src/styles.css` under `@layer components` as named classes (e.g. `.card { @apply bg-white p-4 rounded }`).
- Do not delete a component's `.css` file without first removing its `styleUrls` reference in the component decorator.

If you want, I can convert remaining per-component styles to global utilities and remove their `.css` files.

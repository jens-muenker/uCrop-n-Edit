# TypeScript JSDoc / TSDoc (Angular)

Details: [`principles.md`](principles.md) (DOC-01, DOC-02, DOC-03, DOC-05). The doc text itself is written in English, as in the examples.

## Scope

- Angular frontends: `**/src/**/*.ts` (admin, customer or template apps)
- Excluded: generated clients, e.g. `projects/swagger-client/**` (DOC-09)
- Components, services, models, guards, pipes, interceptors, private helpers
- Public **and** private methods/properties (DOC-01)

## Classes / interfaces

```typescript
/**
 * Loads and manages the user list of the admin UI.
 *
 * OnPush + signals avoid unnecessary change detection on tab switches
 * in the nested feature navigation.
 */
@Component({ ... })
export class UserListComponent { }
```

```typescript
/**
 * Domain model of a user for display across features.
 *
 * `enabled` reflects moderator approval, which is not the same as email verification.
 */
export interface User {
  id: string;
  email: string;
  enabled: boolean;
}
```

## Methods

```typescript
/**
 * Loads users page by page from the backend.
 *
 * Retries only on network errors; 4xx are passed to the caller as domain errors.
 *
 * @param page page index (0-based)
 * @param size page size; default from AppConstants
 * @returns Observable with the user list and metadata
 */
getUsers(page: number, size: number): Observable<PagedUsers> { }
```

- `@param` for **all** parameters (DOC-05)
- `@returns` for every return value (omit for `void`/`undefined`, or document explicitly if relevant)

## Signals / computed

```typescript
/** Loading state; true blocks a second submit in the template. */
readonly loading = signal(false);

/**
 * Only approved users for the table view.
 * Filtered on the client because the backend filter is only planned for v2.
 */
readonly enabledUsers = computed(() => this.users().filter(u => u.enabled));
```

## Services

```typescript
/**
 * HTTP access to the user endpoints.
 *
 * Injected via `inject()` instead of constructor DI so that tests can mock more easily.
 */
@Injectable({ providedIn: 'root' })
export class UserService { }
```

## Tests

```typescript
/**
 * Checks that the empty state is rendered for an empty API response.
 *
 * Why a separate test: regression from ticket #456 (wrong @empty branch).
 */
it('should show empty state when no users', () => { ... });
```

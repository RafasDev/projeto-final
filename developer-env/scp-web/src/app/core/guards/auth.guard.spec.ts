import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot, UrlTree, provideRouter } from '@angular/router';
import { authGuard, rhGuard } from './auth.guard';
import { AuthService } from '../services/auth.service';

describe('authGuard & rhGuard', () => {
  const route = {} as ActivatedRouteSnapshot;
  const state = {} as RouterStateSnapshot;

  function setup(loggedIn: boolean, rh: boolean) {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        {
          provide: AuthService,
          useValue: {
            isLoggedIn: () => loggedIn,
            isRH: () => rh,
          },
        },
      ],
    });
    return TestBed.inject(Router);
  }

  it('authGuard deve permitir autenticado e redirecionar anônimo para /login', () => {
    setup(true, false);
    expect(TestBed.runInInjectionContext(() => authGuard(route, state))).toBe(true);

    TestBed.resetTestingModule();
    const router = setup(false, false);
    const result = TestBed.runInInjectionContext(() => authGuard(route, state));
    expect(result instanceof UrlTree).toBe(true);
    expect(router.serializeUrl(result as UrlTree)).toBe('/login');
  });

  it('rhGuard deve permitir apenas RH e redirecionar demais perfis para /ponto', () => {
    setup(true, true);
    expect(TestBed.runInInjectionContext(() => rhGuard(route, state))).toBe(true);

    TestBed.resetTestingModule();
    const router = setup(true, false);
    const result = TestBed.runInInjectionContext(() => rhGuard(route, state));
    expect(result instanceof UrlTree).toBe(true);
    expect(router.serializeUrl(result as UrlTree)).toBe('/ponto');
  });
});

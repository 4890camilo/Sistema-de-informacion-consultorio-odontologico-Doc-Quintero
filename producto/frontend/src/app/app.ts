import { Component, signal } from '@angular/core';
import { NavigationEnd, Router, RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from './auth/auth';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, CommonModule],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App {
  protected readonly title = signal('doc-quintero-frontend');

  private enLogin = true;

  constructor(public authService: AuthService, router: Router) {
    router.events.subscribe(evento => {
      if (evento instanceof NavigationEnd) {
        this.enLogin = evento.urlAfterRedirects.startsWith('/auth/login');
      }
    });
    authService.iniciarControlInactividad();
  }

  mostrarMenu(): boolean {
    return !this.enLogin && this.authService.isLoggedIn();
  }
}

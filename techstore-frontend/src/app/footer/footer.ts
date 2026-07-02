import { Component } from '@angular/core';

@Component({
  selector: 'app-footer',
  templateUrl: './footer.html',
  standalone: false,
  styleUrl: './footer.css'
})
export class FooterComponent {
  year = new Date().getFullYear();
}

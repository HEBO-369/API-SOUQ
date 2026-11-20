import { Component, OnInit } from '@angular/core';
import { Category } from '../../../../models';
import { MOCK_CATEGORIES } from '../../../../mocks/mock-data';

@Component({
  selector: 'app-category-strip',
  standalone: true,
  templateUrl: './category-strip.html',
  styleUrl: './category-strip.css',
})
export class CategoryStripComponent implements OnInit {
  categories: Category[] = [];

  ngOnInit(): void {
    // TODO: fetch the popular categories from the backend (less than or equal 7 categories)
    this.categories = MOCK_CATEGORIES.slice(0, 7);
  }
}
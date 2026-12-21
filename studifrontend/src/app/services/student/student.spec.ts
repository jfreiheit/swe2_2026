import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Student } from '../../shared/student';
import { StudentService } from './student';

describe('StudentService', () => {
  const baseUrl = 'http://localhost:8080/student';
  const maria: Student = {
    id: 1,
    vorname: 'Maria',
    nachname: 'Schmidt',
    matrikelnummer: 's0590001',
    semester: 3,
  };
  let service: StudentService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(StudentService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  test('getAll() liest alle Studierenden', () => {
    let result: Student[] = [];

    service.getAll().subscribe((students) => (result = students));

    const req = httpMock.expectOne(baseUrl);
    expect(req.request.method).toBe('GET');
    req.flush([maria]);
    expect(result).toEqual([maria]);
  });

  test('update() schickt nur die Änderungen per PATCH', () => {
    service.update(1, { semester: 4 }).subscribe();

    const req = httpMock.expectOne(`${baseUrl}/1`);
    expect(req.request.method).toBe('PATCH');
    expect(req.request.body).toEqual({ semester: 4 });
    req.flush({ ...maria, semester: 4 });
  });

  test('delete() löscht per DELETE /student/{id}', () => {
    service.delete(1).subscribe();

    const req = httpMock.expectOne(`${baseUrl}/1`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null, { status: 204, statusText: 'No Content' });
  });
});

---
applyTo: "src/**/frontend/**/*.tsx,src/**/frontend/**/*.css,src/main/frontend/**/*"
---

# Interfejs Użytkownika

- Design system: shadcn/ui na Tailwind CSS.
- Komponenty: Button, Card, Form, Input, Dialog dla głównych interakcji.
- Paleta kolorów definiuje theme.config.ts; nie dodawaj hardcodowanych kolorów.
- Responsive: mobile first, media queries od 640px (`sm:`, `md:`, `lg:`).
- Accessibility: aria-labels dla inputs, semantic HTML5, keyboard navigation (Tab, Enter, Escape).
- Stan: React Query (@tanstack/react-query) do pobierania, React Hook Form do formularzy.
- Error handling: pokaż komunikat błędu użytkownikowi, zaloguj w konsoli.

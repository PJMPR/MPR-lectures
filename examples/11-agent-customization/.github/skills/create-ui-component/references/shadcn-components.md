# shadcn/ui — Komponenty do formularzy

Katalog komponentów dostępnych w `shadcn/ui` dla UI formularzy.

## Główne komponenty

### Button
```tsx
import { Button } from "@/components/ui/button";

<Button onClick={handleSubmit}>Wyślij</Button>
<Button variant="outline">Anuluj</Button>
<Button disabled>Ładowanie...</Button>
```

### Form (z React Hook Form)
```tsx
import { useForm } from "react-hook-form";
import {
  Form,
  FormControl,
  FormDescription,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/components/ui/form";

const form = useForm({ defaultValues: { name: "" } });
<FormField
  control={form.control}
  name="name"
  render={({ field }) => (
    <FormItem>
      <FormLabel>Nazwa</FormLabel>
      <FormControl>
        <Input placeholder="Wpisz..." {...field} />
      </FormControl>
      <FormDescription>Wymagane</FormDescription>
      <FormMessage />
    </FormItem>
  )}
/>
```

### Input
```tsx
import { Input } from "@/components/ui/input";

<Input
  type="text"
  placeholder="Wpisz..."
  aria-label="Pole wejściowe"
  {...register("field")}
/>
```

### Card
```tsx
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";

<Card>
  <CardHeader>
    <CardTitle>Tytuł</CardTitle>
    <CardDescription>Opis</CardDescription>
  </CardHeader>
  <CardContent>Treść</CardContent>
</Card>
```

### Dialog
```tsx
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle, DialogTrigger } from "@/components/ui/dialog";

<Dialog open={open} onOpenChange={setOpen}>
  <DialogTrigger asChild>
    <Button>Otwórz</Button>
  </DialogTrigger>
  <DialogContent>
    <DialogHeader>
      <DialogTitle>Tytuł dialogu</DialogTitle>
      <DialogDescription>Opis</DialogDescription>
    </DialogHeader>
    <div>Treść</div>
  </DialogContent>
</Dialog>
```

## State Management

- **React Query** (`@tanstack/react-query`): `useQuery` dla GET, `useMutation` dla POST/PUT/DELETE.
- **React Hook Form**: `useForm`, `useFieldArray` dla dynamic fields, `register`, `watch`.
- **Tailwind CSS**: `className="..."` zamiast inline styles.

## Responsive Classes

```tsx
<div className="w-full md:w-1/2 lg:w-1/3">
  Responsive width: 100% mobile, 50% tablet, 33% desktop
</div>
```

## Accessibility

- Każdy input musi mieć `<label>` z `htmlFor`.
- `aria-label` dla icon buttons.
- `aria-describedby` dla error messages.
- Semantic HTML: `<form>`, `<section>`, `<nav>`.
- Keyboard: Tab, Enter, Escape — testuj ręcznie.

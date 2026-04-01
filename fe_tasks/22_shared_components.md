# Task 22: Shared Component Library — Shared UI System

## Objective

Build the complete shared component library that all other tasks depend on. These are the base UI primitives — buttons, inputs, cards, badges, modals, tables, skeletons, and charts — designed to be reusable across every page in the app.

---

## What to Do

### Overview

After building all pages (Tasks 01-21), this task consolidates all shared UI into a cohesive component library. If you've already built components during other tasks, consolidate and polish them here. If not, build them now.

### Components to Build

---

## 1. Button (`src/components/ui/Button.tsx`)

```tsx
// Variants: "primary" | "secondary" | "ghost" | "danger" | "outline"
// Sizes: "sm" | "md" | "lg"
// States: default, hover, active, disabled, loading

interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: "primary" | "secondary" | "ghost" | "danger" | "outline";
  size?: "sm" | "md" | "lg";
  loading?: boolean;
  children: React.ReactNode;
}
```

**Styles:**
- Primary: bg-primary-600, white text, hover:bg-primary-700, rounded-input (8px)
- Secondary: bg-slate-100, text-main, hover:bg-slate-200
- Ghost: transparent, hover:bg-slate-100
- Danger: bg-danger, white text, hover:bg-danger/90
- Outline: border border-border, bg-white, hover:bg-slate-50
- Loading: spinner icon replaces or accompanies text, pointer-events-none
- Sizes: sm=px-3 py-1.5 text-sm, md=px-4 py-2 text-sm, lg=px-6 py-3 text-base

---

## 2. Input (`src/components/ui/Input.tsx`)

```tsx
interface InputProps extends React.InputHTMLAttributes<HTMLInputElement> {
  label?: string;
  error?: string;
  hint?: string;
}
```

**Styles:**
- Label: text-sm font-medium text-main, mb-1
- Input: border border-border rounded-input px-3 py-2 text-sm w-full
- Focus: ring-2 ring-primary/20 border-primary outline-none
- Error: border-danger ring-danger/20, error message below in text-danger text-xs
- Hint: text-muted text-xs below input

---

## 3. Select (`src/components/ui/Select.tsx`)

```tsx
interface SelectProps extends React.SelectHTMLAttributes<HTMLSelectElement> {
  label?: string;
  error?: string;
  options: { value: string; label: string }[];
  placeholder?: string;
}
```

**Styles:** Same as Input. Options use native `<select>` with custom arrow icon.

---

## 4. Textarea (`src/components/ui/Textarea.tsx`)

```tsx
interface TextareaProps extends React.TextareaHTMLAttributes<HTMLTextAreaElement> {
  label?: string;
  error?: string;
}
```

---

## 5. Card (`src/components/ui/Card.tsx`)

```tsx
interface CardProps { children: React.ReactNode; className?: string; }
interface CardHeaderProps { children: React.ReactNode; className?: string; }
interface CardContentProps { children: React.ReactNode; className?: string; }
interface CardFooterProps { children: React.ReactNode; className?: string; }
```

**Styles:**
- Card: bg-surface border border-border rounded-card shadow-card p-6
- CardHeader: font-semibold text-lg mb-4
- CardContent: text-sm
- CardFooter: mt-4 pt-4 border-t border-border

---

## 6. Badge (`src/components/ui/Badge.tsx`)

```tsx
// Variants: "default" | "success" | "danger" | "warning" | "info" | "outline"
// Sizes: "sm" | "md"

interface BadgeProps {
  variant?: BadgeVariant;
  size?: "sm" | "md";
  children: React.ReactNode;
  className?: string;
}
```

**Styles:**
- Default: bg-slate-100 text-slate-700
- Success: bg-green-100 text-green-700
- Danger: bg-red-100 text-red-700
- Warning: bg-amber-100 text-amber-700
- Info: bg-blue-100 text-blue-700
- Outline: border border-current text-current bg-transparent
- All: rounded-full px-2.5 py-0.5 text-xs font-semibold

---

## 7. DirectionBadge (`src/components/ui/DirectionBadge.tsx`)

```tsx
interface DirectionBadgeProps { direction: "BUY" | "SELL"; }
```

- BUY: bg-blue-100 text-blue-700
- SELL: bg-red-100 text-red-700
- Pill shape

---

## 8. ResultBadge (`src/components/ui/ResultBadge.tsx`)

```tsx
interface ResultBadgeProps { result: "WIN" | "LOSS" | "BREAKEVEN" | "PARTIAL"; }
```

- WIN: bg-green-100 text-green-700
- LOSS: bg-red-100 text-red-700
- BREAKEVEN: bg-amber-100 text-amber-700
- PARTIAL: bg-slate-100 text-slate-700

---

## 9. KpiCard (`src/components/ui/KpiCard.tsx`)

```tsx
interface KpiCardProps {
  label: string;
  value: string | number;
  delta?: { value: string; positive: boolean };
  icon?: React.ReactNode;
  loading?: boolean;
}
```

**Styles:**
- White surface, 16px radius, subtle border, 16px padding
- Icon (left): 40px circle, bg-primary-50, primary icon color
- Value: 28px bold, main color
- Label: 14px muted
- Delta: small pill badge (green if positive, red if negative)
- Loading: skeleton replaces value/label

---

## 10. Modal (`src/components/ui/Modal.tsx`)

```tsx
interface ModalProps {
  open: boolean;
  onClose: () => void;
  title?: string;
  children: React.ReactNode;
  footer?: React.ReactNode;
  size?: "sm" | "md" | "lg";
}
```

**Styles:**
- Overlay: fixed inset-0 bg-black/50 backdrop-blur-sm z-50
- Content: fixed top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 bg-white rounded-card shadow-xl z-50
- Sizes: sm=max-w-md, md=max-w-lg, lg=max-w-2xl
- Close button: X icon top-right
- Footer: border-t border-border pt-4
- Animation: fade in overlay, scale in content

---

## 11. Table (`src/components/ui/Table.tsx`)

```tsx
interface TableProps { children: React.ReactNode; className?: string; }
interface TableHeaderProps { children: React.ReactNode; }
interface TableBodyProps { children: React.ReactNode; }
interface TableRowProps { children: React.ReactNode; onClick?: () => void; }
interface TableHeadProps { children: React.ReactNode; sortable?: boolean; }
interface TableCellProps { children: React.ReactNode; className?: string; }
```

**Styles:**
- Container: white surface, 16px radius, overflow-hidden
- Header: bg-slate-50 border-b border-border text-xs font-semibold uppercase tracking-wide text-muted
- Rows: border-b border-border/50 hover:bg-slate-50
- Cells: px-4 py-3 text-sm
- Sticky header: position sticky top-0

---

## 12. Skeleton (`src/components/ui/Skeleton.tsx`)

```tsx
interface SkeletonProps { className?: string; width?: string; height?: string; }
```

**Styles:**
- bg-slate-200 rounded animate-pulse
- Use for: lines of text, cards, table rows, KPI values

---

## 13. EmptyState (`src/components/ui/EmptyState.tsx`)

```tsx
interface EmptyStateProps {
  icon?: React.ReactNode;  // Lucide icon
  title: string;
  description?: string;
  action?: { label: string; onClick: () => void };
}
```

**Styles:**
- Centered, vertical flex, gap-3, py-12
- Icon: 48px, muted color
- Title: text-lg font-semibold
- Description: text-sm text-muted, max-w-sm
- Action: primary button

---

## 14. Toast / Notification (`src/components/ui/Toast.tsx`)

```tsx
// Simple toast system using React context
interface ToastProps { message: string; type: "success" | "error" | "info"; }
// Use a simple context + portal approach
// Auto-dismiss after 4 seconds
// Position: bottom-right fixed
```

---

## 15. Tabs (`src/components/ui/Tabs.tsx`)

```tsx
interface TabsProps { tabs: { id: string; label: string; icon?: React.ReactNode }[]; activeTab: string; onChange: (id: string) => void; children: React.ReactNode; }
interface TabPanelProps { id: string; children: React.ReactNode; }
```

**Styles:**
- Tab buttons: border-b-2 border-transparent, hover=text-primary
- Active: border-b-2 border-primary text-primary
- Panel: pt-4

---

## 16. Toggle (`src/components/ui/Toggle.tsx`)

```tsx
interface ToggleProps { checked: boolean; onChange: (checked: boolean) => void; label?: string; }
```

**Styles:**
- Track: w-10 h-5 rounded-full bg-border (off) or bg-primary (on)
- Thumb: w-4 h-4 rounded-full bg-white shadow transition
- Animation: transition-colors 200ms
- When on: track bg-primary, thumb slides right
- When off: track bg-border, thumb slides left

---

## 17. StarRating (`src/components/ui/StarRating.tsx`)

```tsx
interface StarRatingProps {
  value: number;       // 0-5
  onChange?: (value: number) => void;  // undefined = display only
  size?: "sm" | "md" | "lg";
}
```

**Styles:**
- Stars: filled = amber/gold (#F59E0B), empty = gray outline
- Interactive: hover fills stars up to cursor position
- Display only: no hover effects, no pointer cursor
- Sizes: sm=16px, md=20px, lg=24px

---

## 18. DateRangePicker (`src/components/ui/DateRangePicker.tsx`)

```tsx
interface DateRangePickerProps {
  value: { from: string; to: string };
  onChange: (range: { from: string; to: string }) => void;
  placeholder?: string;
}
```

**Styles:**
- Input: shows formatted date range as text
- On click: dropdown calendar (can use react-datepicker library)
- Quick presets: Today, Last 7 Days, Last 30 Days, This Month, Custom
- Apply button confirms selection

---

## 19. FileUpload / DropZone (`src/components/ui/FileUpload.tsx`)

```tsx
interface FileUploadProps {
  accept?: string; // e.g. "image/*,.xlsx"
  multiple?: boolean;
  maxSize?: number; // MB
  onFiles: (files: File[]) => void;
  preview?: boolean;
}
```

**Styles:**
- Drop zone: dashed border-2 border-border rounded-card p-8 text-center
- Drag over: border-primary bg-primary-50
- Icon: upload cloud icon
- Text: instructions
- File input: hidden, triggered by clicking zone
- Preview: show file list with name + size + remove button

---

## 20. Tooltip (`src/components/ui/Tooltip.tsx`)

```tsx
interface TooltipProps { content: string; children: React.ReactNode; side?: "top" | "bottom" | "left" | "right"; }
```

**Styles:**
- Use a simple span with data-tooltip + CSS, or react-portal
- Dark background (#0F172A), white text, rounded, small text
- Position: absolute, offset from trigger
- Animation: fade in

---

## 21. Avatar (`src/components/ui/Avatar.tsx`)

```tsx
interface AvatarProps {
  src?: string;        // image URL
  name: string;        // for initials fallback
  size?: "sm" | "md" | "lg" | "xl";
  role?: "ADMIN" | "USER";
}
```

**Styles:**
- Image: rounded-full, object-cover
- Fallback: initials from name, colored bg (admin = purple tint, user = blue tint)
- Sizes: sm=24px, md=32px, lg=40px, xl=80px

---

## 22. Chart Components (`src/components/charts/`)

Build Recharts wrappers for consistent styling:

```tsx
// AreaChart.tsx
interface AreaChartProps { data: ChartData[]; dataKey: string; color?: string; height?: number; }
// Recharts AreaChart with gradient fill, no gridlines, styled tooltip

// BarChart.tsx
interface BarChartProps { data: ChartData[]; dataKey: string; nameKey?: string; color?: string; horizontal?: boolean; }
// Recharts BarChart with consistent styling

// DonutChart.tsx
interface DonutChartProps { data: { name: string; value: number; color: string }[]; size?: number; centerLabel?: string; }
// Recharts PieChart with inner radius for donut, custom legend

// LineChart.tsx
interface LineChartProps { data: ChartData[]; dataKeys: string[]; colors?: string[]; height?: number; }
// Recharts LineChart with multiple lines support

// ChartContainer.tsx — wrapper that handles: loading skeleton, empty state, responsive container
```

**Chart design tokens:**
- Primary: #2563EB
- Success: #22C55E
- Danger: #EF4444
- Warning: #F59E0B
- Text: #64748B
- Grid: none or very subtle (#E2E8F0)
- Axis labels: 12px, #64748B
- Tooltip: white surface, shadow-card, rounded, border
- Responsive container: use `<ResponsiveContainer width="100%" height={300}>`

---

## 23. Utility Functions (`src/utils/`)

```ts
// src/utils/cn.ts
export function cn(...classes: (string | undefined | null | false)[]) {
  return clsx(...classes);
}

// src/utils/formatters.ts
export function formatCurrency(value: number, currency = "USD"): string
export function formatDate(date: string | Date, format = "short"): string
export function formatDateTime(date: string | Date): string
export function formatRelativeTime(date: string | Date): string  // "2 hours ago"
export function formatNumber(value: number, decimals = 2): string
export function formatRMultiple(value: number): string  // "+2.4R"
export function formatPercent(value: number): string    // "68.5%"
```

---

## 24. TypeScript Types (`src/types/`)

Ensure all shared types are exported from `src/types/index.ts`:

- User, UserProfile
- Trade, TradeReview, TradeImage
- Setup, MistakeTag
- AnalyticsReport, AnalyticsWorkspaceReport
- BillingInfo, BillingInvoice
- AdminUser, AdminMetrics
- API Error responses

---

## Verification

1. All components export cleanly — no TypeScript errors
2. Run `npm run build` in frontend — must pass with zero errors
3. All pages import from shared components
4. Storybook or manual test: render each component in isolation
5. Consistent design tokens across all components
6. No hardcoded colors — use design token CSS variables

---

## Notes

- Build all components in `src/components/ui/` directory
- Build chart wrappers in `src/components/charts/` directory
- Use CSS variables for all design tokens so theme changes are easy
- Components should be self-contained with no external dependencies beyond what's in package.json
- Lucide React is the icon library — use consistent icon sizes
- Every component should accept `className` for override flexibility
- All interactive components need proper `aria-*` attributes for accessibility

-- Run this SQL once in your Supabase Dashboard -> SQL Editor (Project: cdhltybodaraquefwwgs)
-- Supabase stores bookings and enquiries only (no login/sign-up required).

create table if not exists public.bookings (
  id uuid primary key default gen_random_uuid(),
  booking_code text not null unique,
  user_id text,
  room_id text not null,
  room_name text not null,
  guest_name text not null check (char_length(guest_name) >= 2),
  guest_email text not null,
  guest_phone text not null,
  check_in date not null,
  check_out date not null,
  nights integer not null check (nights >= 1),
  adults integer not null default 1 check (adults >= 1),
  children integer not null default 0 check (children >= 0),
  price_per_night numeric(10, 2) not null check (price_per_night >= 0),
  total_amount numeric(10, 2) not null check (total_amount >= 0),
  special_requests text default '',
  booking_status text not null default 'Pending'
    check (booking_status in ('Pending', 'Confirmed', 'Cancelled', 'Completed')),
  payment_status text not null default 'Unpaid'
    check (payment_status in ('Unpaid', 'Verified')),
  created_at timestamptz not null default now(),
  constraint valid_stay_dates check (check_out > check_in)
);

create table if not exists public.enquiries (
  id uuid primary key default gen_random_uuid(),
  name text not null check (char_length(name) >= 2),
  phone text default '',
  message text not null check (char_length(message) >= 5),
  created_at timestamptz not null default now()
);

alter table public.bookings enable row level security;
alter table public.enquiries enable row level security;

-- Allow website visitors to submit booking requests (always starts Pending / Unpaid).
drop policy if exists "Allow public booking inserts" on public.bookings;
create policy "Allow public booking inserts"
  on public.bookings
  for insert
  to anon, authenticated
  with check (
    booking_status = 'Pending'
    and payment_status = 'Unpaid'
  );

-- Allow website visitors to submit contact enquiries.
drop policy if exists "Allow public enquiry inserts" on public.enquiries;
create policy "Allow public enquiry inserts"
  on public.enquiries
  for insert
  to anon, authenticated
  with check (true);

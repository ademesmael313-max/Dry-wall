# CeilingCraft — Supabase Setup Guide (Beginner Friendly)

This app is **offline-first**: it builds and runs with the 8 local sample designs even before you connect Supabase.

When you're ready to enable cloud sync and the Admin Panel:

## 1. Create a free Supabase project
1. Go to [https://supabase.com](https://supabase.com) and create a free account.
2. Click **New project**, pick a name (e.g. `ceilingcraft`), set a strong database password, and choose a nearby region.

## 2. Create the database tables & security policies
1. In your Supabase Dashboard, open **SQL Editor** → **New query**.
2. Paste the entire contents of `supabase/schema.sql` and click **Run**.
3. Open another **New query**, paste the entire contents of `supabase/storage.sql`, and click **Run**.

## 3. Create your Admin user
1. Go to **Authentication** → **Users** → **Add user** → **Create new user**.
2. Enter your email and a strong password, and check **Auto Confirm User**.
3. Go back to **SQL Editor** and promote that user to `admin`:
   ```sql
   update public.profiles
   set role = 'admin'
   where email = 'YOUR_ADMIN_EMAIL@example.com';
   ```

## 4. Add keys to `local.properties`
1. In Supabase Dashboard, go to **Project Settings** → **API**.
2. Copy:
   - **Project URL**
   - **anon / publishable key**
3. Open `local.properties` in the root of this Android project (git-ignored) and add:
   ```properties
   SUPABASE_URL=https://YOUR-PROJECT-REF.supabase.co
   SUPABASE_PUBLISHABLE_KEY=YOUR_ANON_PUBLISHABLE_KEY
   ```

> **Security rule:** NEVER put the `service_role` / secret key in `local.properties`, source code, or the APK. All admin permissions are enforced on the server with Row Level Security (`public.is_admin()`).

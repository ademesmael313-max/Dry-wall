-- CeilingCraft Storage Buckets & Policies
-- Run this AFTER schema.sql in Supabase Dashboard -> SQL Editor

-- 1. Create public-read buckets with size & MIME limits
insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values
    (
        'design-images',
        'design-images',
        true,
        10485760, -- 10 MB per image
        array['image/jpeg', 'image/png', 'image/webp']
    ),
    (
        'design-videos',
        'design-videos',
        true,
        104857600, -- 100 MB per video
        array['video/mp4', 'video/quicktime']
    )
on conflict (id) do update
set
    public = excluded.public,
    file_size_limit = excluded.file_size_limit,
    allowed_mime_types = excluded.allowed_mime_types;

-- 2. Storage RLS policies (uses public.is_admin() from schema.sql)
-- Anyone can view design images and videos
create policy "Public can view design images"
    on storage.objects
    for select
    to anon, authenticated
    using (bucket_id = 'design-images');

create policy "Public can view design videos"
    on storage.objects
    for select
    to anon, authenticated
    using (bucket_id = 'design-videos');

-- Only admins can upload, update, or delete media
create policy "Admins can upload design media"
    on storage.objects
    for insert
    to authenticated
    with check (
        bucket_id in ('design-images', 'design-videos')
        and public.is_admin()
    );

create policy "Admins can update design media"
    on storage.objects
    for update
    to authenticated
    using (
        bucket_id in ('design-images', 'design-videos')
        and public.is_admin()
    );

create policy "Admins can delete design media"
    on storage.objects
    for delete
    to authenticated
    using (
        bucket_id in ('design-images', 'design-videos')
        and public.is_admin()
    );

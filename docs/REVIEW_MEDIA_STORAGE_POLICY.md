# Review photo upload policy (V8)

- Maximum five photos per review, selected from JPEG / PNG / WebP.
- Browser downscales photos to a max 1600px edge and WebP quality ~0.78.
- Backend checks content type, JPEG/PNG/WebP file signatures, max 3MiB each and 5 images; max request ~16MiB at web server.
- No videos in V8. Video storage/transcoding will be evaluated later.
- Photos are stored in an S3-compatible object store, not the Git repo, MySQL BLOBs, or local server disk.
- `review_photo` contains review linkage, storage key and order; only public HTTPS URLs are sent to clients.
- Reviews use paged backend results (five per page); lists render resized thumbnails and load full media only when needed.

## Required deployment configuration

- `REVIEW_MEDIA_BUCKET`: object storage bucket name
- `REVIEW_MEDIA_REGION`: AWS region, or `auto` for Cloudflare R2
- `REVIEW_MEDIA_ENDPOINT`: optional S3-compatible HTTPS API endpoint (required for R2)
- `REVIEW_MEDIA_PUBLIC_BASE_URL`: HTTPS public read origin pointing at the same bucket (`https://...`), with read-only public permission
- `AWS_ACCESS_KEY_ID` and `AWS_SECRET_ACCESS_KEY`: restricted write/delete credentials for the bucket; never commit to Git

Use scoped keys, TLS, retention policies, lifecycle cleanup for orphaned objects, bucket CORS on public reads, and monitor storage/egress. Do not publicly allow bucket writes. Server-mediated uploads mean the frontend does **not** receive object storage credentials.

## Database safety

The new `ReviewPhoto` JPA entity needs a new `review_photo` table. **Back up the database before running a backend with `JPA_DDL_AUTO=update`** (it can apply this schema automatically). For managed production databases, use `JPA_DDL_AUTO=validate` and apply the reviewed `backend/docs/sql/2026-10-19-review-photo.sql` in a separately approved migration. The patch/testing script does not run SQL or start the backend server.

Until these credentials, schema, and public read URLs are set up, photo submissions return an explicit error, while text-only reviews keep working. A successful build does not prove cloud uploads work. Test real photo upload and retrieval after configuring the object storage and DB.

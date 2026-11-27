import boto3
from botocore.config import Config
from app.core.config import settings

s3_client = boto3.client(
    's3',
    endpoint_url=settings.S3_ENDPOINT_URL,
    aws_access_key_id=settings.S3_ACCESS_KEY,
    aws_secret_access_key=settings.S3_SECRET_KEY,
    region_name=settings.S3_REGION,
    config=Config(signature_version='s3v4')
)

def upload_file_to_s3(file_obj, file_key: str, content_type: str = "audio/mp4"):
    s3_client.upload_fileobj(
        file_obj, 
        settings.S3_BUCKET_NAME, 
        file_key,
        ExtraArgs={'ContentType': content_type}
    )

def generate_presigned_url(file_key: str, expiration: int = 3600):
    try:
        return s3_client.generate_presigned_url(
            'get_object',
            Params={'Bucket': settings.S3_BUCKET_NAME, 'Key': file_key},
            ExpiresIn=expiration
        )
    except Exception as e:
        print(f"Error generating presigned URL: {e}")
        return None

def delete_file_from_s3(file_key: str):
    try:
        s3_client.delete_object(Bucket=settings.S3_BUCKET_NAME, Key=file_key)
        print(f"Deleted S3 file: {file_key}")
    except Exception as e:
        print(f"Failed to delete S3 file {file_key}: {e}")
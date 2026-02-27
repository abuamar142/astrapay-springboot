export interface BaseResponse<T> {
    requestId: string;
    success: boolean;
    message: string;
    data: T;
}
    
import { Toast } from './toast';

export default function ToastCode() {
  return (
    <>
      <Toast type="success">Good message</Toast>
      <Toast type="error">Bad message</Toast>
    </>
  );
}

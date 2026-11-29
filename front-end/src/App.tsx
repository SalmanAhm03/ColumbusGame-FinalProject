import React from 'react';
import './App.css';
import { BackendStatus } from './game';

interface AppState {
  backendStatus: BackendStatus | null;
  errorMessage: string;
}

class App extends React.Component<Record<string, never>, AppState> {
  state: AppState = {
    backendStatus: null,
    errorMessage: ''
  };

  componentDidMount(): void {
    this.checkBackend();
  }

  private checkBackend = async (): Promise<void> => {
    try {
      const response = await fetch('/api/status');
      if (!response.ok) {
        throw new Error(`Backend returned HTTP ${response.status}`);
      }

      const status: BackendStatus = await response.json();
      this.setState({ backendStatus: status, errorMessage: '' });
    } catch (error) {
      this.setState({
        backendStatus: null,
        errorMessage: error instanceof Error ? error.message : 'Backend request failed.'
      });
    }
  };

  render(): React.ReactNode {
    const { backendStatus, errorMessage } = this.state;

    return (
      <main className="page">
        <h1>Christopher Columbus Adventure</h1>
        <p>Final project frontend scaffold</p>

        {backendStatus && (
          <section className="status success">
            <h2>Backend connection successful</h2>
            <p>{backendStatus.message}</p>
          </section>
        )}

        {errorMessage && (
          <section className="status error">
            <h2>Backend connection unavailable</h2>
            <p>{errorMessage}</p>
          </section>
        )}
      </main>
    );
  }
}

export default App;
